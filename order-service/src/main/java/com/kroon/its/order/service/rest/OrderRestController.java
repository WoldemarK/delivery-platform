package com.kroon.its.order.service.rest;

import com.kroon.its.order.service.dto.CreateOrderRequest;
import com.kroon.its.order.service.dto.OrderResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;

@Tag(name = "Orders", description = "Public API for order management")
public interface OrderRestController {

    @Operation(summary = "Create order", description = """
            Creates a new customer order.
            
            The request must contain:
            - Customer UUID
            - Delivery address
            - Delivery city
            - Delivery postal code
            - Delivery country code
            - At least one order item
            
            Each order item must contain a valid product UUID
            and a positive quantity.
            """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Order successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "404", description = "Customer or product not found"),
            @ApiResponse(responseCode = "409", description = "Order cannot be created due to business constraints")
    })
    ResponseEntity<OrderResponse> createOrder(@Valid
                                              @io.swagger.v3.oas.annotations.parameters.RequestBody(
                                                      description = "Order creation details",
                                                      required = true) CreateOrderRequest request
    );
}
