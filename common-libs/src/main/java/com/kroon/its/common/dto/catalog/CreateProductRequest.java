package com.kroon.its.common.dto.catalog;

import com.kroon.its.common.dto.catalog.conf.CurrencyCode;
import com.kroon.its.common.dto.catalog.conf.Price;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CreateProductRequest
        (

                @NotBlank(message = "Name is required")
                @Size(max = 200, message = "Name must not exceed 200 characters")
                String name,

                @Size(max = 2000, message = "Description must not exceed 2000 characters")
                String description,

                @Price
                BigDecimal price,

                @CurrencyCode
                String currency
        ) {
}
