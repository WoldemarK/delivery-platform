package com.kroon.its.order.service.mapper;

import com.kroon.its.order.service.dto.OrderResponse;
import com.kroon.its.order.service.entity.Order;
import com.kroon.its.order.service.entity.OrderItem;
import com.kroon.its.order.service.entity.saga.command.DeliveryReservationItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "orderId", source = "id")
    OrderResponse toOrderResponse(Order order);

    OrderResponse.Item toOrderItemResponse(OrderItem item);

     DeliveryReservationItem toDeliveryReservationItem(OrderItem item);
}
