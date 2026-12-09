package com.kroon.its.order.service.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kroon.its.order.service.entity.Order;
import com.kroon.its.order.service.entity.outbox.OutboxMessage;
import com.kroon.its.order.service.entity.outbox.OutboxMessageStatus;
import com.kroon.its.order.service.entity.saga.SagaInstance;
import com.kroon.its.order.service.entity.saga.SagaStep;
import com.kroon.its.order.service.entity.saga.command.DeliveryReservationCommand;
import com.kroon.its.order.service.mapper.OrderMapper;
import com.kroon.its.order.service.repository.OutboxMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutboxCommandServiceImplTest {

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private OutboxMessageRepository outboxMessageRepository;

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OutboxCommandServiceImpl service;

    private Order order;
    private SagaInstance sagaInstance;

    @BeforeEach
    void setUp(
    ) {
        order = mock(Order.class);
        sagaInstance = mock(SagaInstance.class);

        var orderId = UUID.randomUUID();
        var customerId = UUID.randomUUID();
        var sagaId = UUID.randomUUID();

        when(order.getId()).thenReturn(orderId);
        when(order.getCustomerId()).thenReturn(customerId);
        when(sagaInstance.getId()).thenReturn(sagaId);
        when(sagaInstance.getOrder()).thenReturn(order);
    }

    @Test
    void shouldCreateAndSaveDeliveryReservationCommand(
    ) throws Exception {
        String payload = """
                {
                    "orderId": "%s"
                }
                """.formatted(order.getId());

        when(objectMapper.writeValueAsString(any(DeliveryReservationCommand.class)))
                .thenReturn(payload);
        when(outboxMessageRepository.save(any(OutboxMessage.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.createDeliveryReservationCommand(sagaInstance);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getMessageType()).isEqualTo("DELIVERY_RESERVATION_COMMAND");
        assertThat(result.getMessageVersion()).isEqualTo(1);
        assertThat(result.getAggregateType()).isEqualTo("ORDER");
        assertThat(result.getAggregateId()).isEqualTo(order.getId());
        assertThat(result.getSagaId()).isEqualTo(sagaInstance.getId());
        assertThat(result.getCorrelationId()).isEqualTo(sagaInstance.getId());
        assertThat(result.getCausationId()).isNull();
        assertThat(result.getSagaStep()).isEqualTo(SagaStep.RESERVE_DELIVERY);
        assertThat(result.getPayload()).isEqualTo(payload);
        assertThat(result.getStatus()).isEqualTo(OutboxMessageStatus.PENDING);
        assertThat(result.getAttempts()).isZero();
        assertThat(result.getOccurredAt()).isNotNull();

        verify(outboxMessageRepository).save(any(OutboxMessage.class));
    }

    @Test
    void shouldBuildCorrectDeliveryReservationCommand(
    ) throws Exception {
        var customerId = UUID.randomUUID();

        when(order.getCustomerId()).thenReturn(customerId);
        when(objectMapper.writeValueAsString(any(DeliveryReservationCommand.class))).thenReturn("{}");
        when(outboxMessageRepository.save(any(OutboxMessage.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.createDeliveryReservationCommand(sagaInstance);

        var captor = ArgumentCaptor.forClass(DeliveryReservationCommand.class);

        verify(objectMapper).writeValueAsString(captor.capture());

        DeliveryReservationCommand command = captor.getValue();

        assertThat(command.orderId()).isEqualTo(order.getId());
        assertThat(command.customerId()).isEqualTo(customerId);
    }

    @Test
    void shouldSetCorrectOutboxMetadata(
    ) throws Exception {

        when(objectMapper.writeValueAsString(any(DeliveryReservationCommand.class)))
                .thenReturn("{\"test\":true}");
        when(outboxMessageRepository.save(any(OutboxMessage.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.createDeliveryReservationCommand(sagaInstance);

        assertThat(result.getAggregateType()).isEqualTo("ORDER");
        assertThat(result.getAggregateId()).isEqualTo(order.getId());
        assertThat(result.getSagaId()).isEqualTo(sagaInstance.getId());
        assertThat(result.getCorrelationId()).isEqualTo(sagaInstance.getId());
        assertThat(result.getSagaStep()).isEqualTo(SagaStep.RESERVE_DELIVERY);
        assertThat(result.getMessageType()).isEqualTo("DELIVERY_RESERVATION_COMMAND");
        assertThat(result.getStatus()).isEqualTo(OutboxMessageStatus.PENDING);
        assertThat(result.getAttempts()).isEqualTo(0);
        assertThat(result.getCausationId()).isNull();
    }


    @Test
    void shouldGenerateUniqueMessageId(
    ) throws Exception {

        when(objectMapper.writeValueAsString(any(DeliveryReservationCommand.class)))
                .thenReturn("{}");
        when(outboxMessageRepository.save(any(OutboxMessage.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var first = service.createDeliveryReservationCommand(sagaInstance);

        var second = service.createDeliveryReservationCommand(sagaInstance);

        assertThat(first.getId()).isNotNull();
        assertThat(second.getId()).isNotNull();
        assertThat(first.getId()).isNotEqualTo(second.getId());
    }
}