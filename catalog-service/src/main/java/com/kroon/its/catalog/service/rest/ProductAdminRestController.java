package com.kroon.its.catalog.service.rest;

import com.kroon.its.common.dto.catalog.ProductResponse;
import com.kroon.its.common.dto.catalog.UpdateProductPriceRequest;
import com.kroon.its.common.dto.catalog.UpdateProductRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

@Tag(name = "Product Administration", description = "Internal API for product management")
public interface ProductAdminRestController {

    @Operation(summary = "Update product", description = """
            Updates product information by its UUID.
            
            Allows modification of product attributes
            according to the provided UpdateProductRequest.
            """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    ResponseEntity<ProductResponse> updateProduct(@Parameter(description = "Product UUID",
                                                          example = "550e8400-e29b-41d4-a716-446655440000")
                                                  UUID id,
                                                  @Valid UpdateProductRequest request);

    @Operation(summary = "Update product price", description = """
            Updates the price of an existing product.
            
            The product is identified by its UUID.
            Price validation is performed according to
            UpdateProductPriceRequest constraints.
            """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product price successfully updated"
            ),
            @ApiResponse(responseCode = "400", description = "Invalid price data"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    ResponseEntity<ProductResponse> updateProductPrice(@Parameter(description = "Product UUID",
                                                               example = "550e8400-e29b-41d4-a716-446655440000")
                                                       UUID id,
                                                       @Valid UpdateProductPriceRequest request);
}
