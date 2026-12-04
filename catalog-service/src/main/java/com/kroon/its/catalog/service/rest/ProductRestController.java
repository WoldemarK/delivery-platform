package com.kroon.its.catalog.service.rest;

import com.kroon.its.common.dto.catalog.CreateProductRequest;
import com.kroon.its.common.dto.catalog.ProductResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;

import java.util.Set;
import java.util.UUID;

@Tag(name = "Products", description = "Public API for product management")
public interface ProductRestController {

    Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "name",
            "price",
            "createdAt",
            "updatedAt"
    );

    @Operation(summary = "Create product", description = "Creates a new product and returns its details.")
    @ApiResponses(value = {@ApiResponse(responseCode = "201", description = "Product successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid product data"),
            @ApiResponse(responseCode = "409", description = "Product already exists")
    })
    ResponseEntity<ProductResponse> createProduct(@Valid
                                                  @io.swagger.v3.oas.annotations.parameters.RequestBody(
                                                          description = "Product creation data",
                                                          required = true
                                                  ) CreateProductRequest request);

    @Operation(summary = "Get product by ID", description = "Retrieves product details by its UUID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product successfully retrieved"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    ResponseEntity<ProductResponse> getProductById(@Parameter(description = "Product UUID",
            example = "550e8400-e29b-41d4-a716-446655440000") UUID id);

    @Operation(summary = "Get products", description = """
            Retrieves a paginated list of products.
            
            Supports filtering by active status and sorting.
            
            Default pagination:
            - Page: 0
            - Size: 20
            - Sort: createdAt DESC
            
            Only allowed sort fields can be used.
            """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products successfully retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sorting parameters")
    })
    ResponseEntity<Page<ProductResponse>> getProducts(@Parameter(description = "Filter products by active status",
                                                              example = "true") Boolean active,
                                                      @ParameterObject
                                                      @PageableDefault(
                                                              size = 20,
                                                              sort = "createdAt",
                                                              direction = Sort.Direction.DESC) Pageable pageable);
}
