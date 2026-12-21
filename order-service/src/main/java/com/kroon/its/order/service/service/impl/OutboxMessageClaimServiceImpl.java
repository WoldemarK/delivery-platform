package com.kroon.its.order.service.service.impl;

import com.kroon.its.order.service.entity.outbox.OutboxMessage;
import com.kroon.its.order.service.entity.outbox.OutboxMessageStatus;
import com.kroon.its.order.service.repository.OutboxMessageRepository;
import com.kroon.its.order.service.service.OutboxMessageClaimService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OutboxMessageClaimServiceImpl implements OutboxMessageClaimService {

    private final OutboxMessageRepository outboxMessageRepository;

    @Override
    @Transactional
    public List<OutboxMessage> claimPendingMessages(
    ) {
        List<OutboxMessage> messages = outboxMessageRepository.findPendingMessagesForUpdate();

        Instant lockedAt = Instant.now();

        messages.forEach(message -> {
            message.setStatus(OutboxMessageStatus.IN_PROGRESS);
            message.setLockedAt(lockedAt);
        });

        return messages;
    }
}
