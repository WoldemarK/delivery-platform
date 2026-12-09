package com.kroon.its.order.service.service.impl;

import com.kroon.its.common.dto.catalog.PriceQuoteItemResponse;
import com.kroon.its.common.dto.order.client.catalog.PriceQuoteRequest;
import com.kroon.its.order.service.config.client.CatalogClient;
import com.kroon.its.order.service.dto.CreateOrderRequest;
import com.kroon.its.order.service.dto.OrderResponse;
import com.kroon.its.order.service.entity.Order;
import com.kroon.its.order.service.entity.OrderItem;
import com.kroon.its.order.service.entity.saga.SagaInstance;
import com.kroon.its.order.service.entity.saga.SagaStatus;
import com.kroon.its.order.service.entity.saga.SagaStep;
import com.kroon.its.order.service.entity.saga.SagaType;
import com.kroon.its.order.service.exception.MixedCurrencyException;
import com.kroon.its.order.service.mapper.OrderMapper;
import com.kroon.its.order.service.repository.OrderRepository;
import com.kroon.its.order.service.repository.SagaInstanceRepository;
import com.kroon.its.order.service.service.OrderService;
import com.kroon.its.order.service.service.OutboxCommandService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final CatalogClient catalogClient;
    private final OrderRepository orderRepository;
    private final OutboxCommandService outboxCommandService;
    private final SagaInstanceRepository sagaInstanceRepository;

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request
    ) {
        validateRequest(request);

        log.info(
                "Starting order creation. Customer ID: {}, Items count: {}",
                request.customerId(),
                request.items().size()
        );

        Set<UUID> productIds = extractProductIds(request);

        Map<UUID, PriceQuoteItemResponse> quoteItems = getPriceQuoteItems(productIds);

        String currency = resolveCurrency(quoteItems);

        Order order = buildOrder(request, currency);

        calculateOrderItems(request, quoteItems, order);

        // 1. Сохраняем заказ
        Order savedOrder = orderRepository.save(order);

        // 2. Создаём и сохраняем Saga
        SagaInstance sagaInstance = buildSagaInstance(savedOrder);
        SagaInstance savedSaga = sagaInstanceRepository.save(sagaInstance);

        // 3. Создаём Outbox-команду резервирования доставки
        outboxCommandService.createDeliveryReservationCommand(savedSaga);

        logOrderCreation(savedOrder);

        return orderMapper.toOrderResponse(savedOrder);
    }

    private void validateRequest(CreateOrderRequest request
    ) {
        Objects.requireNonNull(request, "Order request must not be null");
        Objects.requireNonNull(request.customerId(), "Customer ID must not be null");
        Objects.requireNonNull(request.deliveryType(), "Delivery type must not be null");
        Objects.requireNonNull(request.items(), "Order items must not be null");

        if (request.items().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
    }

    private Set<UUID> extractProductIds(CreateOrderRequest request
    ) {
        Set<UUID> productIds = request.items()
                .stream()
                .peek(this::validateOrderItem)
                .map(CreateOrderRequest.Item::productId)
                .collect(Collectors.toSet());

        if (productIds.size() != request.items().size()) {
            throw new IllegalArgumentException("Order contains duplicate product IDs");
        }

        return productIds;
    }

    private void validateOrderItem(CreateOrderRequest.Item item
    ) {
        Objects.requireNonNull(item.productId(), "Product ID must not be null");

        if (item.quantity() == null || item.quantity() <= 0) {
            throw new IllegalArgumentException("Product quantity must be greater than zero");
        }
    }

    private Map<UUID, PriceQuoteItemResponse> getPriceQuoteItems(Set<UUID> productIds
    ) {
        var priceQuote = catalogClient.getPriceQuote(new PriceQuoteRequest(productIds.stream().toList()));

        Objects.requireNonNull(priceQuote, "Catalog returned null price quote");
        Objects.requireNonNull(priceQuote.items(), "Catalog returned null price quote items");

        if (priceQuote.items().isEmpty()) {
            throw new IllegalStateException("Catalog returned an empty price quote");
        }

        Map<UUID, PriceQuoteItemResponse> quoteItems = priceQuote.items()
                .stream()
                .collect(Collectors.toMap(
                        PriceQuoteItemResponse::productId,
                        Function.identity()
                ));

        if (!quoteItems.keySet().equals(productIds)) {
            throw new IllegalStateException("Catalog response does not match requested products");
        }

        return quoteItems;
    }

    private String resolveCurrency(Map<UUID, PriceQuoteItemResponse> quoteItems
    ) {
        Set<String> currencies = quoteItems.values()
                .stream()
                .map(this::extractCurrency)
                .collect(Collectors.toSet());

        if (currencies.size() != 1) {
            throw new MixedCurrencyException("Order items must have the same currency");
        }

        return currencies.iterator().next();
    }

    private String extractCurrency(PriceQuoteItemResponse item
    ) {
        if (item.currency() == null || item.currency().isBlank()) {
            throw new IllegalStateException("Catalog returned product without currency: " + item.productId());
        }

        return item.currency();
    }

    private void calculateOrderItems(CreateOrderRequest request,
                                     Map<UUID, PriceQuoteItemResponse> quoteItems,
                                     Order order
    ) {
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (int position = 0; position < request.items().size(); position++) {
            CreateOrderRequest.Item requestItem = request.items().get(position);

            PriceQuoteItemResponse quoteItem = quoteItems.get(requestItem.productId());

            validateUnitPrice(quoteItem);

            BigDecimal itemTotal = quoteItem.unitPrice().multiply(BigDecimal.valueOf(requestItem.quantity()));

            totalAmount = totalAmount.add(itemTotal);

            order.addItem(buildOrderItem(quoteItem, requestItem, position));
        }

        order.setTotalAmount(totalAmount);
    }

    private void validateUnitPrice(PriceQuoteItemResponse quoteItem
    ) {
        Objects.requireNonNull(quoteItem.unitPrice(), "Product unit price must not be null");

        if (quoteItem.unitPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("Product price cannot be negative: " + quoteItem.productId());
        }
    }

    private OrderItem buildOrderItem(PriceQuoteItemResponse quoteItem,
                                     CreateOrderRequest.Item requestItem,
                                     int position
    ) {
        return OrderItem.builder()
                .productId(quoteItem.productId())
                .itemName(quoteItem.productName())
                .quantity(requestItem.quantity())
                .unitPrice(quoteItem.unitPrice())
                .position(position)
                .build();
    }

    private Order buildOrder(CreateOrderRequest request, String currency
    ) {
        return Order.builder()
                .customerId(request.customerId())
                .deliveryType(request.deliveryType())
                .pickupPointId(request.pickupPointId())
                .deliveryAddress(request.deliveryAddress())
                .deliveryCity(request.deliveryCity())
                .deliveryPostalCode(request.deliveryPostalCode())
                .deliveryCountryCode(request.deliveryCountryCode())
                .currency(currency)
                .build();
    }

    private void logOrderCreation(Order order) {
        log.info(
                "Order created successfully. Order ID: {}, Customer ID: {}, Total: {} {}",
                order.getId(),
                order.getCustomerId(),
                order.getTotalAmount(),
                order.getCurrency()
        );
    }

    private SagaInstance buildSagaInstance(Order order) {
        Objects.requireNonNull(order, "Order must not be null");

        log.debug("Building SagaInstance for order: {}", order.getId());

        return SagaInstance.builder()
                .order(order)
                .sagaType(SagaType.ORDER_CREATION)
                .sagaStatus(SagaStatus.DELIVERY_RESERVATION_PENDING)
                .sagaStep(SagaStep.RESERVE_DELIVERY)
                .build();
    }
}
