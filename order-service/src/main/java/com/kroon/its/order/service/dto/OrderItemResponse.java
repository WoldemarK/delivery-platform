package com.kroon.its.order.service.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse
        (
                UUID productId,
                String itemName,
                Integer quantity,
                BigDecimal unitPrice,
                Integer position
        ) {
}
