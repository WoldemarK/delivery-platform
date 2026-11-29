package com.kroon.its.common.dto.catalog;


import com.kroon.its.common.dto.catalog.conf.UniqueProductIds;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record PriceQuoteRequest
        (
                @NotEmpty(message = "Product IDs are required")
                @Size(max = 100,
                        message = "Maximum 100 products are allowed")
                @UniqueProductIds
                List<@NotNull(message = "Product ID must not be null") UUID> productIds
        ) {
}
