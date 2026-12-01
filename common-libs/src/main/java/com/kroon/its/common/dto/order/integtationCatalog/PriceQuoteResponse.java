package com.kroon.its.common.dto.order.integtationCatalog;

import com.kroon.its.common.dto.catalog.PriceQuoteItemResponse;

import java.util.List;

public record PriceQuoteResponse
        (
                List<PriceQuoteItemResponse> items
        ) {
}
