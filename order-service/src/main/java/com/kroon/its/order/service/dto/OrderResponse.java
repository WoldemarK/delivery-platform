package com.kroon.its.order.service.dto;

import com.kroon.its.order.service.entity.DeliveryType;
import com.kroon.its.order.service.entity.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Builder
@Schema(description = "Response containing created order details")
public record OrderResponse(
        @Schema(description = "Unique order UUID", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID orderId,

        @Schema(description = "Customer UUID associated with the order", example = "550e8400-e29b-41d4-a716-446655440001")
        UUID customerId,

        @Schema(description = "Current order status", example = "CREATED")
        OrderStatus status,

        @Schema(description = "Total order amount", example = "249.98")
        BigDecimal totalAmount,

        @Schema(description = "ISO 4217 currency code", example = "EUR")
        String currency,

        @Schema(description = "Estimated delivery time in minutes", example = "45")
        Integer etaMinutes,

        @Schema(description = "Order creation timestamp in UTC",
                example = "2026-12-04T13:30:00Z",
                type = "string",
                format = "date-time")
        Instant createdAt,

        @Schema(description = "List of products included in the order")
        List<Item> items,

        @Schema(description = "Delivery type", example = "PICKUP")
        DeliveryType deliveryType,

        @Schema(description = "Pickup point UUID")
        UUID pickupPointId,

        @Schema(description = "Full delivery address")
        String deliveryAddress,

        @Schema(description = "Delivery city")
        String deliveryCity,

        @Schema(description = "Delivery postal code")
        String deliveryPostalCode,

        @Schema(description = "ISO 3166-1 alpha-2 country code", example = "FI")
        String deliveryCountryCode
) {

    @Schema(description = "Order item details")
    public record Item(

            @Schema(description = "Product UUID", example = "550e8400-e29b-41d4-a716-446655440002")
            UUID productId,

            @Schema(description = "Product name at the time of ordering", example = "Apple iPhone 16 Pro")
            String itemName,

            @Schema(description = "Ordered product quantity",
                    example = "2",
                    minimum = "1")
            int quantity,

            @Schema(description = "Unit price at the time of ordering", example = "124.99")
            BigDecimal unitPrice,

            @Schema(description = "Item position in the order",
                    example = "1",
                    minimum = "1")
            int position
    ) {
    }
}
