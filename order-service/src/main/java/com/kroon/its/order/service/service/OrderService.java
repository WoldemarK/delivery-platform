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
import com.kroon.its.order.service.exception.MixedCurrencyException;
import com.kroon.its.order.service.mapper.OrderMapper;
import com.kroon.its.order.service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CatalogClient catalogClient;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request
    ) {
        log.info("Starting order creation. Customer ID: {}, Items count: {}",
                request.customerId(),
                request.items().size()
        );

        PriceQuoteResponse priceQuote = catalogClient.getPriceQuote(new PriceQuoteRequest(request.items()
                .stream()
                .map(CreateOrderItemRequest::productId)
                .toList()));

        Set<String> currency = priceQuote.items().stream()
                .map(PriceQuoteItemResponse::currency)
                .collect(Collectors.toSet());

        Order order = Order.builder()
                .customerId(request.customerId())
                .deliveryAddress(request.deliveryAddress())
                .deliveryCity(request.deliveryCity())
                .deliveryPostalCode(request.deliveryPostalCode())
                .deliveryCountryCode(request.deliveryCountryCode())
                .currency(currency.iterator().next())
                .build();

        BigDecimal totalAmount = populateOrderItems(order, request, priceQuote);

        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        log.info("Order successfully created. Order ID: {}, Customer ID: {}",
                savedOrder.getId(),
                savedOrder.getCustomerId()
        );

        return OrderMapper.toOrderResponse(savedOrder);
    }

    private BigDecimal populateOrderItems(Order order, CreateOrderRequest request, PriceQuoteResponse priceQuote
    ) {

        Map<UUID, PriceQuoteItemResponse> quoteItems = priceQuote.items()
                .stream()
                .collect(Collectors.toMap(PriceQuoteItemResponse::productId, Function.identity()));

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (int position = 0; position < request.items().size(); position++) {
            CreateOrderItemRequest requestItem = request.items().get(position);

            PriceQuoteItemResponse quoteItem = quoteItems.get(requestItem.productId());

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

        return totalAmount;
    }
}
