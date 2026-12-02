package com.kroon.its.order.service.client.catalog;


import com.kroon.its.common.dto.order.client.catalog.PriceQuoteRequest;
import com.kroon.its.common.dto.order.client.catalog.PriceQuoteResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class CatalogClient {

    private final RestClient restClient;

    public PriceQuoteResponse getPriceQuote(PriceQuoteRequest request) {
        return restClient.post()
                .uri("/api/v1/products/price-quote")
                .body(request)
                .retrieve()
                .body(PriceQuoteResponse.class);
    }
}
