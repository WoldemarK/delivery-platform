package com.kroon.its.order.service.service.outbox;

import java.util.UUID;

public interface OutboxMessageStatusService {

    void markAsPublished(UUID messageId);

    void scheduleRetry(UUID messageId, String errorMessage);

    void markAsFailed(UUID messageId, String errorMessage);
}
