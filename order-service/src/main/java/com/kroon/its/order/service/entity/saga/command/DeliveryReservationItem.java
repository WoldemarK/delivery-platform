package com.kroon.its.order.service.entity.saga.command;

import java.util.UUID;

public record DeliveryReservationItem
        (
                UUID productId,
                String itemName,
                Integer quantity
        ) {
}
