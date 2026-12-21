package com.kroon.its.order.service.service.outbox;

import com.kroon.its.order.service.entity.outbox.OutboxMessage;
import com.kroon.its.order.service.entity.outbox.OutboxMessageStatus;
import com.kroon.its.order.service.repository.OutboxMessageRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxMessageStatusServiceImpl implements OutboxMessageStatusService{

    private final OutboxMessageRepository outboxMessageRepository;

    @Value("${app.outbox.max-attempts:10}")
    private int maxAttempts;

    @Value("${app.outbox.retry-delay-seconds:30}")
    private long retryDelaySeconds;

    @Override
    @Transactional
    public void markAsPublished(UUID messageId
    ) {
        OutboxMessage message = getMessage(messageId);

        message.setStatus(OutboxMessageStatus.PUBLISHED);
        message.setPublishedAt(Instant.now());
        message.setLockedAt(null);
        message.setNextAttemptAt(null);
        message.setLastError(null);
    }

    @Override
    @Transactional
    public void scheduleRetry(UUID messageId, String errorMessage
    ) {
        OutboxMessage message = getMessage(messageId);

        message.setLockedAt(null);
        message.setLastError(errorMessage);

        if (message.getAttempts() >= maxAttempts) {
            message.setStatus(OutboxMessageStatus.FAILED);
            message.setNextAttemptAt(null);
            return;
        }

        message.setStatus(OutboxMessageStatus.PENDING);
        message.setNextAttemptAt(
                Instant.now().plusSeconds(retryDelaySeconds)
        );
    }

    @Override
    @Transactional
    public void markAsFailed(UUID messageId, String errorMessage
    ) {
        OutboxMessage message = getMessage(messageId);

        message.setStatus(OutboxMessageStatus.FAILED);
        message.setLockedAt(null);
        message.setNextAttemptAt(null);
        message.setLastError(errorMessage);
    }

    private OutboxMessage getMessage(UUID messageId) {
        return outboxMessageRepository.findById(messageId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Outbox message not found: " + messageId
                ));
    }
}
