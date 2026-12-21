package com.kroon.its.order.service.service;

import com.kroon.its.order.service.entity.outbox.OutboxMessage;

import java.util.List;

public interface OutboxMessageClaimService {

    List<OutboxMessage> claimPendingMessages();
}
