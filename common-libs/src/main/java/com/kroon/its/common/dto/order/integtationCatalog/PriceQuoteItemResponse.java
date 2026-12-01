package com.kroon.its.common.dto.order.integtationCatalog;

import java.math.BigDecimal;
import java.util.UUID;

public record PriceQuoteItemResponse
        (
                UUID productId,
                String productName,
                BigDecimal unitPrice,
                String currency
        ) {
}
