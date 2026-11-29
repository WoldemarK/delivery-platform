package com.kroon.its.catalog.service.service;

import com.kroon.its.common.dto.catalog.PriceQuoteRequest;
import com.kroon.its.common.dto.catalog.PriceQuoteResponse;

public interface PriceQuoteService {

    PriceQuoteResponse getPriceQuote(PriceQuoteRequest request);
}
