package com.kroon.its.common.dto.catalog;

import com.kroon.its.common.dto.catalog.conf.Price;

import java.math.BigDecimal;

public record UpdateProductPriceRequest
        (
                @Price
                BigDecimal price
        ) {
}
