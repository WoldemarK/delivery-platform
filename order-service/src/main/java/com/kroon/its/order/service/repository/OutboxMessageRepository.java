package com.kroon.its.order.service.repository;

import com.kroon.its.order.service.entity.outbox.OutboxMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OutboxMessageRepository extends JpaRepository<OutboxMessage, UUID> {

    @Query(value = """
        SELECT *
        FROM outbox_messages
        WHERE status = 'PENDING'
          AND (next_attempt_at IS NULL
               OR next_attempt_at <= CURRENT_TIMESTAMP)
        ORDER BY created_at, id
        LIMIT 100
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
    List<OutboxMessage> findPendingMessagesForUpdate();
}
