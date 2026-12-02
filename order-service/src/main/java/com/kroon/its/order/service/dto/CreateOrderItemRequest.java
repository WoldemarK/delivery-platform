package com.kroon.its.order.service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;

import java.util.UUID;

@Builder
public record CreateOrderItemRequest
        (
                @NotNull
                UUID productId,

                @NotNull
                @Positive
                Integer quantity
        ) {
}
