package com.kroon.its.order.service.mapper;

import com.kroon.its.order.service.dto.OrderResponse;
import com.kroon.its.order.service.entity.Order;
import com.kroon.its.order.service.entity.OrderItem;
import com.kroon.its.order.service.entity.OrderStatus;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderMapperTest {
    private final OrderMapper mapper = Mappers.getMapper(OrderMapper.class);

    @Test
    void shouldReturnNullWhenOrderIsNull(
    ) {
        OrderResponse response = mapper.toOrderResponse(null);
        assertNull(response);
    }

    @Test
    void shouldMapOrderToOrderResponse(
    ) {
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        Instant createdAt = Instant.parse("2026-12-03T10:00:00Z");

        OrderItem item = OrderItem.builder()
                .productId(productId)
                .itemName("Pizza")
                .quantity(2)
                .unitPrice(new BigDecimal("15.50"))
                .position(1)
                .build();

        Order order = Order.builder()
                .id(orderId)
                .customerId(customerId)
                .status(OrderStatus.NEW)
                .totalAmount(new BigDecimal("31.00"))
                .currency("EUR")
                .etaMinutes(30)
                .createdAt(createdAt)
                .items(new ArrayList<>(List.of(item)))
                .build();

        OrderResponse response = mapper.toOrderResponse(order);

        assertNotNull(response);

        assertEquals(orderId, response.orderId());
        assertEquals(customerId, response.customerId());
        assertEquals(OrderStatus.NEW, response.status());
        assertEquals(new BigDecimal("31.00"), response.totalAmount());
        assertEquals("EUR", response.currency());
        assertEquals(30, response.etaMinutes());
        assertEquals(createdAt, response.createdAt());
        assertNotNull(response.items());
        assertEquals(1, response.items().size());

        OrderResponse.Item itemResponse = response.items().get(0);

        assertEquals(productId, itemResponse.productId());
        assertEquals("Pizza", itemResponse.itemName());
        assertEquals(2, itemResponse.quantity());
        assertEquals(new BigDecimal("15.50"), itemResponse.unitPrice());
        assertEquals(1, itemResponse.position());
    }

    @Test
    void shouldMapMultipleOrderItems(
    ) {
        OrderItem firstItem = OrderItem.builder()
                .productId(UUID.randomUUID())
                .itemName("Pizza")
                .quantity(2)
                .unitPrice(new BigDecimal("15.00"))
                .position(1)
                .build();

        OrderItem secondItem = OrderItem.builder()
                .productId(UUID.randomUUID())
                .itemName("Burger")
                .quantity(1)
                .unitPrice(new BigDecimal("10.00"))
                .position(2)
                .build();

        Order order = Order.builder()
                .id(UUID.randomUUID())
                .customerId(UUID.randomUUID())
                .status(OrderStatus.NEW)
                .totalAmount(new BigDecimal("40.00"))
                .currency("EUR")
                .etaMinutes(25)
                .createdAt(Instant.now())
                .items(new ArrayList<>(List.of(firstItem, secondItem)))
                .build();


        OrderResponse response = mapper.toOrderResponse(order);

        assertEquals(2, response.items().size());
        assertEquals("Pizza", response.items().get(0).itemName());
        assertEquals("Burger", response.items().get(1).itemName());
        assertEquals(1, response.items().get(0).position());
        assertEquals(2, response.items().get(1).position());
    }

    @Test
    void shouldReturnEmptyItemsWhenOrderHasNoItems(
    ) {
        Order order = Order.builder()
                .id(UUID.randomUUID())
                .customerId(UUID.randomUUID())
                .status(OrderStatus.NEW)
                .totalAmount(BigDecimal.ZERO)
                .currency("EUR")
                .etaMinutes(20)
                .createdAt(Instant.now())
                .items(new ArrayList<>())
                .build();

        OrderResponse response = mapper.toOrderResponse(order);

        assertNotNull(response);
        assertNotNull(response.items());
        assertTrue(response.items().isEmpty());
    }
}