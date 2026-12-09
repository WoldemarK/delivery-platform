package com.kroon.its.order.service.service;

import com.kroon.its.order.service.entity.outbox.OutboxMessage;
import com.kroon.its.order.service.entity.saga.SagaInstance;

public interface OutboxCommandService {

    OutboxMessage createDeliveryReservationCommand(SagaInstance sagaInstance);
}
