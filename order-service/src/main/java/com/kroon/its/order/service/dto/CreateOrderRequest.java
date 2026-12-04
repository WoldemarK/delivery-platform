package com.kroon.its.order.service.dto;

import com.kroon.its.order.service.config.annotation.ValidDeliveryDetails;
import com.kroon.its.order.service.entity.DeliveryType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
@Schema(description = "Request for creating a new customer order")
@ValidDeliveryDetails
public record CreateOrderRequest(

        @NotNull
        @Schema(description = "Customer UUID",
                requiredMode = Schema.RequiredMode.REQUIRED)
        UUID customerId,

        @NotNull
        @Schema(description = "Delivery type",
                example = "PICKUP",
                requiredMode = Schema.RequiredMode.REQUIRED)
        DeliveryType deliveryType,

        @Schema(description = "Pickup point UUID")
        UUID pickupPointId,

        @Size(max = 500)
        @Schema(description = "Full delivery address", maxLength = 500)
        String deliveryAddress,

        @Size(max = 150)
        @Schema(description = "Delivery city", maxLength = 150)
        String deliveryCity,

        @Size(max = 20)
        @Schema(description = "Delivery postal code", maxLength = 20)
        String deliveryPostalCode,

        @Pattern(regexp = "[A-Z]{2}")
        @Schema(description = "ISO 3166-1 alpha-2 country code",
                example = "FI",
                pattern = "[A-Z]{2}")
        String deliveryCountryCode,

        @NotEmpty
        @Size(max = 100)
        @Schema(description = "List of products included in the order")
        List<@NotNull @Valid Item> items
) {
    public record Item(
            @NotNull
            UUID productId,

            @NotNull
            @Positive
            Integer quantity
    ) {
    }
}