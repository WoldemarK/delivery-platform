package com.kroon.its.order.service.service.outbox;

import com.kroon.its.order.service.entity.outbox.OutboxMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxMessagePublisherImpl implements OutboxMessagePublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${app.kafka.topics.delivery-reservation-commands}")
    private String deliveryReservationCommandsTopic;

    @Override
    public CompletableFuture<SendResult<String, String>> publish(OutboxMessage message) {
        return kafkaTemplate.send(
                deliveryReservationCommandsTopic,
                message.getAggregateId().toString(),
                message.getPayload()
        ).whenComplete((result, exception) -> {
            if (exception != null) {
                log.error(
                        "Failed to publish outbox message. MessageId: {}",
                        message.getId(),
                        exception
                );
            } else {
                log.debug(
                        "Outbox message successfully published. MessageId: {}, Partition: {}, Offset: {}",
                        message.getId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset()
                );
            }
        });
    }
}
