package com.kroon.its.order.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
@Schema(description = "Request for creating a new customer order")
public record CreateOrderRequest(
        @NotNull
        @Schema(description = "Customer UUID", example = "550e8400-e29b-41d4-a716-446655440000",
                requiredMode = Schema.RequiredMode.REQUIRED)
        UUID customerId,

        @NotBlank
        @Size(max = 500)
        @Schema(description = "Full delivery address", example = "123 Main Street, Apartment 10",
                maxLength = 500, requiredMode = Schema.RequiredMode.REQUIRED)
        String deliveryAddress,

        @NotBlank
        @Size(max = 150)
        @Schema(description = "Delivery city", example = "Helsinki",
                maxLength = 150, requiredMode = Schema.RequiredMode.REQUIRED)
        String deliveryCity,

        @NotBlank
        @Size(max = 20)
        @Schema(description = "Delivery postal code", example = "00100",
                maxLength = 20, requiredMode = Schema.RequiredMode.REQUIRED)
        String deliveryPostalCode,

        @NotBlank
        @Pattern(regexp = "[A-Z]{2}")
        @Schema(
                description = "Two-letter ISO 3166-1 alpha-2 country code",
                example = "FI",
                pattern = "[A-Z]{2}",
                minLength = 2,
                maxLength = 2,
                requiredMode = Schema.RequiredMode.REQUIRED)
        String deliveryCountryCode,

        @NotEmpty
        @Size(max = 100)
        @Schema(description = "List of products included in the order (1-100 items)",
                requiredMode = Schema.RequiredMode.REQUIRED)
        List<@NotNull @Valid Item> items
) {

    @Schema(description = "Product item included in the order")
    public record Item(

            @NotNull
            @Schema(description = "Product UUID", example = "550e8400-e29b-41d4-a716-446655440001",
                    requiredMode = Schema.RequiredMode.REQUIRED)
            UUID productId,

            @NotNull
            @Positive
            @Schema(description = "Quantity of the product",
                    example = "2",
                    minimum = "1",
                    requiredMode = Schema.RequiredMode.REQUIRED)
            Integer quantity
    ) {
    }
}
