package com.kroon.its.order.service.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record OrderItemResponse
        (
                UUID productId,
                String itemName,
                Integer quantity,
                BigDecimal unitPrice,
                Integer position
        ) {
}
