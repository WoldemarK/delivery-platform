package com.kroon.its.order.service.saga;

public enum SagaStatus {
    STARTED,
    DELIVERY_RESERVATION_PENDING,
    DELIVERY_RESERVED,
    COMPENSATION_PENDING,
    COMPENSATED,
    COMPLETED,
    FAILED
}
