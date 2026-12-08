package com.kroon.its.order.service.entity.outbox;

import com.kroon.its.order.service.entity.saga.SagaStep;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OutboxMessageTest {

    @Test
    void shouldCreateOutboxMessageWithAllFields(
    ) {
        var id = UUID.randomUUID();
        var aggregateId = UUID.randomUUID();
        var sagaId = UUID.randomUUID();
        var correlationId = UUID.randomUUID();
        var causationId = UUID.randomUUID();

        var occurredAt = Instant.now();

        var payload = """
                {
                    "orderId": "123",
                    "amount": 150.50
                }
                """;

        var message = OutboxMessage.builder()
                .id(id)
                .messageType("OrderCreated")
                .messageVersion(1)
                .aggregateType("ORDER")
                .aggregateId(aggregateId)
                .sagaId(sagaId)
                .correlationId(correlationId)
                .causationId(causationId)
                .sagaStep(SagaStep.values()[0])
                .payload(payload)
                .status(OutboxMessageStatus.PENDING)
                .attempts(0)
                .occurredAt(occurredAt)
                .createdAt(occurredAt)
                .build();

        assertEquals(id, message.getId());
        assertEquals("OrderCreated", message.getMessageType());
        assertEquals(1, message.getMessageVersion());
        assertEquals("ORDER", message.getAggregateType());
        assertEquals(aggregateId, message.getAggregateId());
        assertEquals(sagaId, message.getSagaId());
        assertEquals(correlationId, message.getCorrelationId());
        assertEquals(causationId, message.getCausationId());
        assertEquals(SagaStep.values()[0], message.getSagaStep());
        assertEquals(payload, message.getPayload());
        assertEquals(OutboxMessageStatus.PENDING, message.getStatus());
        assertEquals(0, message.getAttempts());
        assertEquals(occurredAt, message.getOccurredAt());
        assertEquals(occurredAt, message.getCreatedAt());
    }

    @Test
    void shouldSetDefaultAttemptsToZero(
    ) {
        var message = OutboxMessage.builder().build();

        assertEquals(0, message.getAttempts());
    }

    @Test
    void shouldSetCreatedAtOnPrePersist(
    ) {
        var message = new OutboxMessage();

        var before = Instant.now();

        message.onCreate();

        var after = Instant.now();

        assertNotNull(message.getCreatedAt());
        assertFalse(message.getCreatedAt().isBefore(before));
        assertFalse(message.getCreatedAt().isAfter(after));
    }

    @Test
    void shouldAllowNullableFields(
    ) {
        var message = OutboxMessage.builder()
                .id(UUID.randomUUID())
                .build();

        assertNull(message.getCausationId());
        assertNull(message.getNextAttemptAt());
        assertNull(message.getPublishedAt());
        assertNull(message.getLastError());
        assertNull(message.getLockedAt());
    }

    @Test
    void shouldUpdateOutboxMessageStatus(
    ) {
        var message = OutboxMessage.builder()
                .status(OutboxMessageStatus.PENDING)
                .build();

        message.setStatus(OutboxMessageStatus.IN_PROGRESS);

        assertEquals(OutboxMessageStatus.IN_PROGRESS, message.getStatus());
    }
}