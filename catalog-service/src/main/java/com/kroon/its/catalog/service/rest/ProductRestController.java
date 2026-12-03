package com.kroon.its.catalog.service.rest;

import com.kroon.its.common.dto.catalog.CreateProductRequest;
import com.kroon.its.common.dto.catalog.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.util.Set;
import java.util.UUID;

public interface ProductRestController {

    Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "name",
            "price",
            "createdAt",
            "updatedAt"
    );

    ResponseEntity<ProductResponse> createProduct(CreateProductRequest request);

    ResponseEntity<ProductResponse> getProductById(UUID id);

    ResponseEntity<Page<ProductResponse>> getProducts(Boolean active, Pageable pageable);
}
