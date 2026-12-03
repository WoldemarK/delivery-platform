package com.kroon.its.order.service.service;

import com.kroon.its.common.dto.catalog.PriceQuoteItemResponse;
import com.kroon.its.common.dto.order.client.catalog.PriceQuoteRequest;
import com.kroon.its.common.dto.order.client.catalog.PriceQuoteResponse;
import com.kroon.its.order.service.client.catalog.CatalogClient;
import com.kroon.its.order.service.dto.CreateOrderItemRequest;
import com.kroon.its.order.service.dto.CreateOrderRequest;
import com.kroon.its.order.service.exception.MixedCurrencyException;
import com.kroon.its.order.service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CatalogClient catalogClient;

    private PriceQuoteResponse getPriceQuote(CreateOrderRequest request
    ) {
        Objects.requireNonNull(request.items(), "Order items must not be null");

        PriceQuoteResponse response =
                catalogClient.getPriceQuote(
                        new PriceQuoteRequest(request.items()
                                .stream()
                                .map(CreateOrderItemRequest::productId)
                                .toList()
                        )
                );

        log.debug("Price quote response: {}", response);

        return response;
    }

    private void validateUniqueProducts(CreateOrderRequest request
    ) {
        long uniqueCount = request.items()
                .stream()
                .map(CreateOrderItemRequest::productId)
                .distinct()
                .count();

        if (uniqueCount != request.items().size()) {
            throw new IllegalArgumentException("Order contains duplicate product IDs");
        }
    }

    private String validateCurrency(PriceQuoteResponse priceQuote
    ) {
        Set<String> currencies = priceQuote.items()
                .stream()
                .map(PriceQuoteItemResponse::currency)
                .collect(Collectors.toSet());

        if (currencies.size() != 1) {
            throw new MixedCurrencyException("Order items must have the same currency");
        }

        return currencies.iterator().next();
    }
}
