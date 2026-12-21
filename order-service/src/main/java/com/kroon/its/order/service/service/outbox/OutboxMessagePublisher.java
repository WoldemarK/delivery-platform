package com.kroon.its.order.service.service.outbox;

import com.kroon.its.order.service.entity.outbox.OutboxMessage;
import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;

public interface OutboxMessagePublisher {

    CompletableFuture<SendResult<String, String>> publish(OutboxMessage message);
}
