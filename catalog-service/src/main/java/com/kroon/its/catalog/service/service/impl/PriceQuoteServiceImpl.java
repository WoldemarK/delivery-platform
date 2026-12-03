package com.kroon.its.catalog.service.service.impl;

import com.kroon.its.catalog.service.entity.Product;
import com.kroon.its.catalog.service.exception.ProductNotActiveException;
import com.kroon.its.catalog.service.exception.ProductNotFoundException;
import com.kroon.its.catalog.service.mapper.ProductMapper;
import com.kroon.its.catalog.service.repository.ProductRepository;
import com.kroon.its.catalog.service.service.PriceQuoteService;
import com.kroon.its.common.dto.catalog.PriceQuoteItemResponse;
import com.kroon.its.common.dto.catalog.PriceQuoteRequest;
import com.kroon.its.common.dto.catalog.PriceQuoteResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PriceQuoteServiceImpl implements PriceQuoteService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional(readOnly = true)
    public PriceQuoteResponse getPriceQuote(PriceQuoteRequest request
    ) {
        Objects.requireNonNull(request, "PriceQuoteRequest must not be null");

        List<UUID> productIds = request.productIds();

        Map<UUID, Product> productsById = productRepository.findAllById(request.productIds())
                .stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        for (UUID productId : productIds) {
            if (!productsById.containsKey(productId)) {
                throw new ProductNotFoundException(productId);
            }
        }
        for (UUID productId : productIds) {
            Product product = productsById.get(productId);
            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new ProductNotActiveException(productId);
            }
        }
        List<PriceQuoteItemResponse> items = productIds.stream()
                .map(id -> productMapper.toPriceQuoteItemResponse(productsById.get(id)))
                .collect(Collectors.toList());

        return new PriceQuoteResponse(items);
    }
}
