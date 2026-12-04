package com.kroon.its.catalog.service.rest;

import com.kroon.its.common.dto.catalog.PriceQuoteRequest;
import com.kroon.its.common.dto.catalog.PriceQuoteResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Product Price Quotes",
        description = "API for retrieving product price quotes"
)
public interface PriceQuoteRestController {
    @Operation(summary = "Get price quote", description = """
            Retrieves price quote information for a list of products.
            
            Business rules:
            - All requested products must exist.
            - All requested products must be active.
            - Duplicate product IDs are allowed and will be returned
              according to the requested list.
            """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Price quote successfully generated"),
            @ApiResponse(responseCode = "400", description = "Invalid request or validation error"),
            @ApiResponse(responseCode = "404", description = "One or more products not found"),
            @ApiResponse(responseCode = "409", description = "One or more products are inactive")
    })
    PriceQuoteResponse getPriceQuote(@Valid
                                     @io.swagger.v3.oas.annotations.parameters.RequestBody(
                                             description = "List of product IDs for price calculation",
                                             required = true)
                                     PriceQuoteRequest request);
}
