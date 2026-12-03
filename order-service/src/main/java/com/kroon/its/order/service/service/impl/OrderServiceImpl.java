package com.kroon.its.order.service.service.impl;

import com.kroon.its.common.dto.catalog.PriceQuoteItemResponse;
import com.kroon.its.common.dto.order.client.catalog.PriceQuoteRequest;
import com.kroon.its.common.dto.order.client.catalog.PriceQuoteResponse;
import com.kroon.its.order.service.client.catalog.CatalogClient;
import com.kroon.its.order.service.dto.CreateOrderItemRequest;
import com.kroon.its.order.service.dto.CreateOrderRequest;
import com.kroon.its.order.service.dto.OrderResponse;
import com.kroon.its.order.service.entity.Order;
import com.kroon.its.order.service.entity.OrderItem;
import com.kroon.its.order.service.exception.MixedCurrencyException;
import com.kroon.its.order.service.mapper.OrderMapper;
import com.kroon.its.order.service.repository.OrderRepository;
import com.kroon.its.order.service.service.OrderService;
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

    private final OrderRepository orderRepository;
    private final CatalogClient catalogClient;

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {

        Objects.requireNonNull(request, "Order request must not be null");
        Objects.requireNonNull(request.items(), "Order items must not be null");

        log.info(
                "Starting order creation. Customer ID: {}, Items count: {}",
                request.customerId(),
                request.items().size()
        );

        if (request.items().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        Set<UUID> requestedProductIds = request.items()
                .stream()
                .peek(item -> {
                    Objects.requireNonNull(
                            item.productId(),
                            "Product ID must not be null"
                    );

                    if (item.quantity() == null || item.quantity() <= 0) {
                        throw new IllegalArgumentException(
                                "Product quantity must be greater than zero"
                        );
                    }
                })
                .map(CreateOrderItemRequest::productId)
                .collect(Collectors.toSet());

        if (requestedProductIds.size() != request.items().size()) {
            throw new IllegalArgumentException(
                    "Order contains duplicate product IDs"
            );
        }

        PriceQuoteResponse priceQuote = catalogClient.getPriceQuote(new PriceQuoteRequest(requestedProductIds.stream().toList()));

        Objects.requireNonNull(priceQuote, "Catalog returned null price quote");
        Objects.requireNonNull(priceQuote.items(), "Catalog returned null price quote items");

        if (priceQuote.items().isEmpty()) {
            throw new IllegalStateException("Catalog returned an empty price quote");
        }

        Map<UUID, PriceQuoteItemResponse> quoteItems = priceQuote.items()
                .stream()
                .collect(Collectors.toMap(PriceQuoteItemResponse::productId, Function.identity()));

        if (!quoteItems.keySet().equals(requestedProductIds)) {
            throw new IllegalStateException("Catalog response does not match requested products");
        }

        Set<String> currencies = quoteItems.values()
                .stream()
                .map(item -> {
                    if (item.currency() == null || item.currency().isBlank()) {
                        throw new IllegalStateException("Catalog returned product without currency: " + item.productId());
                    }
                    return item.currency();
                }).collect(Collectors.toSet());

        if (currencies.size() != 1) {
            throw new MixedCurrencyException("Order items must have the same currency");
        }

        String currency = currencies.iterator().next();

        Order order = Order.builder()
                .customerId(request.customerId())
                .deliveryAddress(request.deliveryAddress())
                .deliveryCity(request.deliveryCity())
                .deliveryPostalCode(request.deliveryPostalCode())
                .deliveryCountryCode(request.deliveryCountryCode())
                .currency(currency)
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (int position = 0; position < request.items().size(); position++) {

            CreateOrderItemRequest requestItem = request.items().get(position);

            PriceQuoteItemResponse quoteItem = quoteItems.get(requestItem.productId());

            Objects.requireNonNull(quoteItem.unitPrice(), "Product unit price must not be null");

            if (quoteItem.unitPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalStateException("Product price cannot be negative: " + quoteItem.productId());
            }

            BigDecimal itemTotal = quoteItem.unitPrice().multiply(BigDecimal.valueOf(requestItem.quantity()));

            totalAmount = totalAmount.add(itemTotal);

            OrderItem orderItem = OrderItem.builder()
                    .productId(quoteItem.productId())
                    .itemName(quoteItem.productName())
                    .quantity(requestItem.quantity())
                    .unitPrice(quoteItem.unitPrice())
                    .position(position)
                    .build();

            order.addItem(orderItem);
        }

        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        log.info(
                "Order created successfully. Order ID: {}, Customer ID: {}, Total: {} {}",
                savedOrder.getId(),
                savedOrder.getCustomerId(),
                savedOrder.getTotalAmount(),
                savedOrder.getCurrency()
        );

        return OrderMapper.toOrderResponse(savedOrder);
    }
}
