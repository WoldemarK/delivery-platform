package com.kroon.its.order.service.entity.saga.command;

import lombok.Builder;

import java.util.UUID;

@Builder
public record DeliveryReservationItem
        (
                UUID productId,
                String itemName,
                Integer quantity
        ) {
}
