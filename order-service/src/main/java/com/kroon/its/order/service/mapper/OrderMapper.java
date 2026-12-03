package com.kroon.its.order.service.mapper;

import com.kroon.its.order.service.dto.OrderItemResponse;
import com.kroon.its.order.service.dto.OrderResponse;
import com.kroon.its.order.service.entity.Order;
import com.kroon.its.order.service.entity.OrderItem;

import java.util.List;

public final class OrderMapper {

    private OrderMapper() {
    }

    public static OrderResponse toOrderResponse(Order order
    ) {
        if (order == null) {
            return null;
        }
        List<OrderItem> orderItems = order.getItems();

        List<OrderItemResponse> orderItemResponses = orderItems
                .stream()
                .map(item ->
                        OrderItemResponse.builder()
                                .productId(item.getProductId())
                                .itemName(item.getItemName())
                                .quantity(item.getQuantity())
                                .unitPrice(item.getUnitPrice())
                                .position(item.getPosition())
                                .build())
                .toList();

        return OrderResponse.builder()
                .orderId(order.getId())
                .customerId(order.getCustomerId())
                .status(order.getStatus().name())
                .totalAmount(order.getTotalAmount())
                .createdAt(order.getCreatedAt())
                .currency(order.getCurrency())
                .etaMinutes(order.getEtaMinutes())
                .items(orderItemResponses)
                .build();
    }


}
