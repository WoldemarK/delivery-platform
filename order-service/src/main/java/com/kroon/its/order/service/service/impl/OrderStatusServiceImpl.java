package com.kroon.its.order.service.service.impl;

import com.kroon.its.order.service.command.ChangeOrderStatusCommand;
import com.kroon.its.order.service.entity.Order;
import com.kroon.its.order.service.entity.OrderStatus;
import com.kroon.its.order.service.entity.OrderStatusHistory;
import com.kroon.its.order.service.exception.InvalidOrderStatusTransitionException;
import com.kroon.its.order.service.exception.OrderNotFoundException;

import com.kroon.its.order.service.repository.OrderRepository;
import com.kroon.its.order.service.repository.OrderStatusHistoryRepository;
import com.kroon.its.order.service.service.OrderStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;


@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class OrderStatusServiceImpl implements OrderStatusService {

    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;


    @Override
    @Transactional
    public void changeStatus(@Valid ChangeOrderStatusCommand request
    ) {
        log.info(
                "Changing order status: orderId={}, newStatus={}, source={}",
                request.orderId(),
                request.newStatus(),
                request.source()
        );

        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() ->
                        new OrderNotFoundException(request.orderId()));

        OrderStatus previousStatus = order.getStatus();

        if (previousStatus == request.newStatus()) {
            return;
        }

        if (!isTransitionAllowed(previousStatus, request.newStatus())) {
            throw new InvalidOrderStatusTransitionException(
                    previousStatus.name(),
                    request.newStatus().name()
            );
        }
        order.setStatus(request.newStatus());

        orderRepository.save(order);

        OrderStatusHistory history = OrderStatusHistory.builder()
                .orderId(order.getId())
                .previousStatus(previousStatus)
                .newStatus(request.newStatus())
                .source(request.source())
                .reason(request.reason())
                .correlationId(request.correlationId())
                .sagaId(request.sagaId())
                .changedBy(request.changedBy())
                .build();

        orderStatusHistoryRepository.save(history);
    }

    private boolean isTransitionAllowed(OrderStatus currentStatus, OrderStatus newStatus) {
        return switch (currentStatus) {
            case NEW -> newStatus == OrderStatus.PROCESSING
                    || newStatus == OrderStatus.CANCEL_REQUESTED;
            case PROCESSING -> newStatus == OrderStatus.CONFIRMED
                    || newStatus == OrderStatus.CANCEL_REQUESTED;
            case CONFIRMED -> newStatus == OrderStatus.IN_DELIVERY
                    || newStatus == OrderStatus.CANCEL_REQUESTED;
            case IN_DELIVERY -> newStatus == OrderStatus.DELIVERY_FAILED
                    || newStatus == OrderStatus.DELIVERED
                    || newStatus == OrderStatus.RETURNING
                    || newStatus == OrderStatus.CANCEL_REQUESTED;
            case DELIVERY_FAILED -> newStatus == OrderStatus.IN_DELIVERY
                    || newStatus == OrderStatus.RETURNING
                    || newStatus == OrderStatus.CANCEL_REQUESTED;
            case RETURNING -> newStatus == OrderStatus.RETURNED;
            case CANCEL_REQUESTED -> newStatus == OrderStatus.CANCELLED
                    || newStatus == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED, RETURNED -> false;
        };
    }
}

