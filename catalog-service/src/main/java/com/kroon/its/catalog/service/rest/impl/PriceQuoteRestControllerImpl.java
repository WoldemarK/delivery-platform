package com.kroon.its.catalog.service.rest.impl;

import com.kroon.its.catalog.service.rest.PriceQuoteRestController;
import com.kroon.its.catalog.service.service.PriceQuoteService;
import com.kroon.its.common.dto.catalog.PriceQuoteRequest;
import com.kroon.its.common.dto.catalog.PriceQuoteResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class PriceQuoteRestControllerImpl implements PriceQuoteRestController {

    private final PriceQuoteService priceQuoteService;

    @Override
    @PostMapping("/price-quote")
    public PriceQuoteResponse getPriceQuote(@Valid @RequestBody PriceQuoteRequest request) {
        return priceQuoteService.getPriceQuote(request);
    }
}
