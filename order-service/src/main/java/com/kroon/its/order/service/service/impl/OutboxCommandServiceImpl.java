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
import com.kroon.its.order.service.service.OutboxCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxCommandServiceImpl implements OutboxCommandService {

    private static final int MESSAGE_VERSION = 1;
    private static final String AGGREGATE_TYPE = "ORDER";
    private static final String MESSAGE_TYPE = "DELIVERY_RESERVATION_COMMAND";

    private final ObjectMapper objectMapper;
    private final OutboxMessageRepository outboxMessageRepository;
    private final OrderMapper orderMapper;

    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public OutboxMessage createDeliveryReservationCommand(SagaInstance sagaInstance
    ) {
        Order order = sagaInstance.getOrder();

        DeliveryReservationCommand command = buildDeliveryReservationCommand(order);

        String payload = serialize(command);

        UUID messageId = UUID.randomUUID();
        Instant occurredAt = Instant.now();

        OutboxMessage outbox = buildOutboxMessage
                (
                        messageId,
                        order,
                        payload,
                        occurredAt,
                        sagaInstance
                );

        return outboxMessageRepository.save(outbox);
    }

    private String serialize(DeliveryReservationCommand command
    ) {
        try {
            return objectMapper.writeValueAsString(command);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Failed to serialize delivery reservation command", e);
        }
    }

    private OutboxMessage buildOutboxMessage(UUID messageId,
                                             Order order,
                                             String payload,
                                             Instant occurredAt,
                                             SagaInstance sagaInstance

    ) {
        return OutboxMessage.builder()
                .id(messageId)
                .messageType(MESSAGE_TYPE)
                .messageVersion(MESSAGE_VERSION)
                .aggregateType(AGGREGATE_TYPE)
                .aggregateId(order.getId())
                .sagaId(sagaInstance.getId())
                .correlationId(sagaInstance.getId())
                .causationId(null)
                .sagaStep(SagaStep.RESERVE_DELIVERY)
                .payload(payload)
                .status(OutboxMessageStatus.PENDING)
                .attempts(0)
                .occurredAt(occurredAt)
                .build();
    }

    private DeliveryReservationCommand buildDeliveryReservationCommand(Order order
    ) {
        return DeliveryReservationCommand.builder()
                .orderId(order.getId())
                .customerId(order.getCustomerId())
                .deliveryType(order.getDeliveryType())
                .deliveryAddress(order.getDeliveryAddress())
                .deliveryCity(order.getDeliveryCity())
                .deliveryPostalCode(order.getDeliveryPostalCode())
                .deliveryCountryCode(order.getDeliveryCountryCode())
                .pickupPointId(order.getPickupPointId())
                .items(order.getItems()
                        .stream()
                        .map(orderMapper::toDeliveryReservationItem)
                        .toList())
                .build();
    }
}
