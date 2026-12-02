package com.kroon.its.order.service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record CreateOrderRequest(
        @NotNull
        UUID customerId,

        @NotBlank
        @Size(max = 500)
        String deliveryAddress,

        @NotBlank
        @Size(max = 150)
        String deliveryCity,

        @NotBlank
        @Size(max = 20)
        String deliveryPostalCode,

        @NotBlank
        @Pattern(regexp = "[A-Z]{2}")
        String deliveryCountryCode,

        @NotEmpty
        @Size(max = 100)
        List<@NotNull @Valid CreateOrderItemRequest> items
) {
}
