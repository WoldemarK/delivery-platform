package com.kroon.its.order.service.service;

import com.kroon.its.common.dto.catalog.PriceQuoteItemResponse;
import com.kroon.its.common.dto.order.client.catalog.PriceQuoteRequest;
import com.kroon.its.common.dto.order.client.catalog.PriceQuoteResponse;
import com.kroon.its.order.service.client.catalog.CatalogClient;
import com.kroon.its.order.service.dto.CreateOrderItemRequest;
import com.kroon.its.order.service.dto.CreateOrderRequest;
import com.kroon.its.order.service.dto.OrderResponse;
import com.kroon.its.order.service.entity.Order;
import com.kroon.its.order.service.entity.OrderItem;
import com.kroon.its.order.service.mapper.OrderMapper;
import com.kroon.its.order.service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CatalogClient catalogClient;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {

        // 1. Проверяем входящий запрос
        if (request.items().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
        // 2. Проверяем корректность позиций заказа
        Set<UUID> requestedProductIds = request.items()
                .stream()
                .peek(item -> {
                    if (item.quantity() <= 0) {
                        throw new IllegalArgumentException("Product quantity must be greater than zero");
                    }
                })
                .map(CreateOrderItemRequest::productId)
                .collect(Collectors.toSet());

        if (requestedProductIds.size() != request.items().size()) {
            throw new IllegalArgumentException("Order contains duplicate product IDs");
        }
        // 3. Получаем идентификаторы товаров для Catalog Service
        List<UUID> productIds = request.items()
                .stream()
                .map(CreateOrderItemRequest::productId)
                .toList();

        // 4. Получаем актуальную информацию о товарах и ценах
        PriceQuoteResponse priceQuote = catalogClient.getPriceQuote(new PriceQuoteRequest(productIds));

        // 5. Проверяем ответ Catalog Service
        if (priceQuote.items().isEmpty()) {
            throw new IllegalStateException("Catalog returned an empty price quote");
        }
        Map<UUID, PriceQuoteItemResponse> quoteItems = priceQuote.items().stream()
                .collect(Collectors.toMap(PriceQuoteItemResponse::productId, Function.identity()));

        // Проверяем, что Catalog вернул ровно те товары, которые мы запросили
        if (!quoteItems.keySet().equals(requestedProductIds)) {
            throw new IllegalStateException("Catalog response does not match requested products");
        }
        // 6. Проверяем валюту товаров
        Set<String> currencies = quoteItems.values().stream()
                .map(item -> {
                    if (item.currency() == null || item.currency().isBlank()) {
                        throw new IllegalStateException("Catalog returned product without currency: " + item.productId());
                    }
                    return item.currency();
                }).collect(Collectors.toSet());

        String currency = currencies.iterator().next();

        // 7. Формируем заказ
        Order order = Order.builder()
                .customerId(request.customerId())
                .deliveryAddress(request.deliveryAddress())
                .deliveryCity(request.deliveryCity())
                .deliveryPostalCode(request.deliveryPostalCode())
                .deliveryCountryCode(request.deliveryCountryCode())
                .currency(currency)
                .build();

        // 8. Формируем позиции заказа и рассчитываем итоговую стоимость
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

        // 9. Устанавливаем итоговую стоимость
        order.setTotalAmount(totalAmount);

        // 10. Сохраняем заказ
        Order savedOrder = orderRepository.save(order);

        // 11. Возвращаем ответ клиенту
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
