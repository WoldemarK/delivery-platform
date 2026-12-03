package com.kroon.its.order.service.dto;

import com.kroon.its.order.service.entity.OrderStatus;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Builder
public record OrderResponse(
        UUID orderId,
        UUID customerId,
        OrderStatus status,
        BigDecimal totalAmount,
        String currency,
        Integer etaMinutes,
        Instant createdAt,
        List<Item> items
) {

    public record Item(
            UUID productId,
            String itemName,
            int quantity,
            BigDecimal unitPrice,
            int position
    ) {
    }
}
