CREATE TABLE saga_instances
(
    id             UUID PRIMARY KEY,
    order_id       UUID                     NOT NULL,
    saga_type      VARCHAR(50)              NOT NULL,
    status         VARCHAR(50)              NOT NULL,
    current_step   VARCHAR(50),
    failure_reason TEXT,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    version        BIGINT                   NOT NULL DEFAULT 0,

    CONSTRAINT uk_saga_order_type UNIQUE (order_id, saga_type),
    CONSTRAINT fk_saga_instances_order
        FOREIGN KEY (order_id) REFERENCES orders (id)
);