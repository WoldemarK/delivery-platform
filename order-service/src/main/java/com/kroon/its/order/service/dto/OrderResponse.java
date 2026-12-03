package com.kroon.its.order.service.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Builder
public record OrderResponse
        (
                UUID orderId,
                UUID customerId,
                String status,
                BigDecimal totalAmount,
                String currency,
                Integer etaMinutes,
                Instant createdAt,
                List<OrderItemResponse> items
        ) {
}
