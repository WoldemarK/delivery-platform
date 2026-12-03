package com.kroon.its.common.dto.catalog;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Builder
public record ProductResponse
        (
                UUID id,
                String name,
                String description,
                BigDecimal price,
                String currency,
                boolean active,
                Instant createdAt,
                Instant updatedAt,
                Long version
        ) {
}
