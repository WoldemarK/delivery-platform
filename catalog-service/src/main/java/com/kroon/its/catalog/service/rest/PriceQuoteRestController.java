package com.kroon.its.catalog.service.rest;

import com.kroon.its.common.dto.catalog.PriceQuoteRequest;
import com.kroon.its.common.dto.catalog.PriceQuoteResponse;

public interface PriceQuoteRestController {

    PriceQuoteResponse getPriceQuote(PriceQuoteRequest request);
}
