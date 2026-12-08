package com.kroon.its.order.service.saga;


import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "saga_instances")
public class SagaInstances {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    @Column(name = "order_id")
    private UUID orderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "saga_type")
    private SagaType sagaType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private SagaStatus sagaStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_step")
    private SagaStep sagaStep;

    @Column(name = "failure_reason")
    private String failureReason;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Version
    private Long version;

    @PrePersist
    protected void onCreate(
    ) {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;

    }

    @PreUpdate
    protected void onUpdate(
    ) {
        updatedAt = Instant.now();
    }
}
