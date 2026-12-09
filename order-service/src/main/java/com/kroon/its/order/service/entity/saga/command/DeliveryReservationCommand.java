package com.kroon.its.order.service.entity.saga.command;

import com.kroon.its.order.service.entity.DeliveryType;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record DeliveryReservationCommand
        (
                UUID orderId,
                UUID customerId,
                DeliveryType deliveryType,
                String deliveryAddress,
                String deliveryCity,
                String deliveryPostalCode,
                String deliveryCountryCode,
                UUID pickupPointId,
                List<DeliveryReservationItem> items
        ) {
}
