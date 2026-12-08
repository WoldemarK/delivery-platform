CREATE TABLE outbox_messages
(
    id              UUID PRIMARY KEY,
    message_type    VARCHAR(100)             NOT NULL,
    message_version INTEGER                  NOT NULL,
    aggregate_type  VARCHAR(50)              NOT NULL,
    aggregate_id    UUID                     NOT NULL,
    saga_id         UUID                     NOT NULL,
    correlation_id  UUID                     NOT NULL,
    causation_id    UUID,
    saga_step       VARCHAR(50)              NOT NULL,
    payload         JSONB                    NOT NULL,
    occurred_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    status          VARCHAR(20)              NOT NULL,
    attempts        INTEGER                  NOT NULL DEFAULT 0,
    next_attempt_at TIMESTAMP WITH TIME ZONE,
    locked_at       TIMESTAMP WITH TIME ZONE,
    published_at    TIMESTAMP WITH TIME ZONE,
    last_error      TEXT,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT fk_outbox_saga
        FOREIGN KEY (saga_id) REFERENCES saga_instances (id),

    CONSTRAINT chk_outbox_status
        CHECK (status IN ('PENDING', 'IN_PROGRESS', 'PUBLISHED', 'FAILED')),

    CONSTRAINT chk_outbox_attempts
        CHECK (attempts >= 0),

    CONSTRAINT chk_outbox_message_version
        CHECK (message_version > 0)
);

CREATE INDEX idx_outbox_pending
    ON outbox_messages (status, next_attempt_at, created_at);

CREATE INDEX idx_outbox_saga_id
    ON outbox_messages (saga_id);
