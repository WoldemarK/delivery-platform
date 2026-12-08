package com.kroon.its.order.service.service;

import com.kroon.its.order.service.command.ChangeOrderStatusCommand;
import com.kroon.its.order.service.entity.Order;
import com.kroon.its.order.service.entity.OrderStatus;
import com.kroon.its.order.service.entity.OrderStatusHistory;
import com.kroon.its.order.service.exception.InvalidOrderStatusTransitionException;
import com.kroon.its.order.service.exception.OrderNotFoundException;
import com.kroon.its.order.service.repository.OrderRepository;
import com.kroon.its.order.service.repository.OrderStatusHistoryRepository;
import com.kroon.its.order.service.service.impl.OrderStatusServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderStatusServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderStatusHistoryRepository orderStatusHistoryRepository;

    @InjectMocks
    private OrderStatusServiceImpl orderStatusService;

    @Test
    void shouldChangeStatusAndSaveHistory(
    ) {
        var orderId = UUID.randomUUID();

        var order = Order.builder()
                .id(orderId)
                .status(OrderStatus.NEW)
                .build();

        var request = createCommand(orderId, OrderStatus.PROCESSING);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        orderStatusService.changeStatus(request);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PROCESSING);

        verify(orderRepository).save(order);

        var captor = ArgumentCaptor.forClass(OrderStatusHistory.class);

        verify(orderStatusHistoryRepository).save(captor.capture());

        var history = captor.getValue();

        assertThat(history.getOrderId()).isEqualTo(orderId);
        assertThat(history.getPreviousStatus()).isEqualTo(OrderStatus.NEW);
        assertThat(history.getNewStatus()).isEqualTo(OrderStatus.PROCESSING);
        assertThat(history.getSource()).isEqualTo(request.source());
        assertThat(history.getReason()).isEqualTo(request.reason());
        assertThat(history.getCorrelationId()).isEqualTo(request.correlationId());
        assertThat(history.getSagaId()).isEqualTo(request.sagaId());
        assertThat(history.getChangedBy()).isEqualTo(request.changedBy());
    }

    @Test
    void shouldNotChangeStatusWhenStatusIsTheSame(
    ) {
        var orderId = UUID.randomUUID();

        var order = Order.builder()
                .id(orderId)
                .status(OrderStatus.NEW)
                .build();

        var request = createCommand(orderId, OrderStatus.NEW);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        orderStatusService.changeStatus(request);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.NEW);

        verify(orderRepository, never()).save(any());
        verify(orderStatusHistoryRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenOrderDoesNotExist(
    ) {
        var orderId = UUID.randomUUID();

        var request = createCommand(orderId, OrderStatus.PROCESSING);

        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderStatusService.changeStatus(request))
                .isInstanceOf(OrderNotFoundException.class);

        verify(orderRepository, never()).save(any());
        verify(orderStatusHistoryRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenTransitionIsInvalid(
    ) {
        var orderId = UUID.randomUUID();

        var order = Order.builder()
                .id(orderId)
                .status(OrderStatus.NEW)
                .build();

        var request = createCommand(orderId, OrderStatus.DELIVERED);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderStatusService.changeStatus(request))
                .isInstanceOf(InvalidOrderStatusTransitionException.class);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.NEW);

        verify(orderRepository, never()).save(any());
        verify(orderStatusHistoryRepository, never()).save(any());
    }

    @ParameterizedTest
    @MethodSource("validTransitions")
    void shouldAllowValidTransitions(OrderStatus currentStatus, OrderStatus newStatus
    ) {
        var orderId = UUID.randomUUID();

        var order = Order.builder()
                .id(orderId)
                .status(currentStatus)
                .build();

        var request = createCommand(orderId, newStatus);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        orderStatusService.changeStatus(request);

        assertThat(order.getStatus()).isEqualTo(newStatus);

        verify(orderRepository).save(order);
        verify(orderStatusHistoryRepository).save(any(OrderStatusHistory.class));
    }

    static Stream<Arguments> validTransitions() {
        return Stream.of(
                Arguments.of(OrderStatus.NEW, OrderStatus.PROCESSING),
                Arguments.of(OrderStatus.NEW, OrderStatus.CANCEL_REQUESTED),

                Arguments.of(OrderStatus.PROCESSING, OrderStatus.CONFIRMED),
                Arguments.of(OrderStatus.PROCESSING, OrderStatus.CANCEL_REQUESTED),

                Arguments.of(OrderStatus.CONFIRMED, OrderStatus.IN_DELIVERY),
                Arguments.of(OrderStatus.CONFIRMED, OrderStatus.CANCEL_REQUESTED),

                Arguments.of(OrderStatus.IN_DELIVERY, OrderStatus.DELIVERY_FAILED),
                Arguments.of(OrderStatus.IN_DELIVERY, OrderStatus.DELIVERED),
                Arguments.of(OrderStatus.IN_DELIVERY, OrderStatus.RETURNING),
                Arguments.of(OrderStatus.IN_DELIVERY, OrderStatus.CANCEL_REQUESTED),

                Arguments.of(OrderStatus.DELIVERY_FAILED, OrderStatus.IN_DELIVERY),
                Arguments.of(OrderStatus.DELIVERY_FAILED, OrderStatus.RETURNING),
                Arguments.of(OrderStatus.DELIVERY_FAILED, OrderStatus.CANCEL_REQUESTED),

                Arguments.of(OrderStatus.RETURNING, OrderStatus.RETURNED),

                Arguments.of(OrderStatus.CANCEL_REQUESTED, OrderStatus.CANCELLED),
                Arguments.of(OrderStatus.CANCEL_REQUESTED, OrderStatus.DELIVERED)
        );
    }

    @ParameterizedTest
    @EnumSource(
            value = OrderStatus.class,
            names = {"DELIVERED", "CANCELLED", "RETURNED"}
    )
    void shouldNotAllowTransitionsFromTerminalStatuses(OrderStatus terminalStatus
    ) {
        var orderId = UUID.randomUUID();

        var order = Order.builder()
                .id(orderId)
                .status(terminalStatus)
                .build();

        var request = createCommand(orderId, OrderStatus.PROCESSING);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderStatusService.changeStatus(request))
                .isInstanceOf(InvalidOrderStatusTransitionException.class);

        verify(orderRepository, never()).save(any());
        verify(orderStatusHistoryRepository, never()).save(any());
    }

    private ChangeOrderStatusCommand createCommand(UUID orderId, OrderStatus newStatus
    ) {
        return ChangeOrderStatusCommand.builder()
                .orderId(orderId)
                .newStatus(newStatus)
                .source("TEST")
                .reason("Test reason")
                .correlationId(UUID.randomUUID())
                .sagaId(UUID.randomUUID())
                .changedBy("test-user")
                .build();
    }
}
