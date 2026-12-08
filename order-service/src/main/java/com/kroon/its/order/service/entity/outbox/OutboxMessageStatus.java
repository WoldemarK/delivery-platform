package com.kroon.its.order.service.entity.outbox;

public enum OutboxMessageStatus {

    PENDING,
    IN_PROGRESS,
    PUBLISHED,
    FAILED
}
