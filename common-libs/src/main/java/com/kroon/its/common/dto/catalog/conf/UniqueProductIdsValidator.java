package com.kroon.its.common.dto.catalog.conf;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

public class UniqueProductIdsValidator implements ConstraintValidator<UniqueProductIds, List<UUID>> {
    @Override
    public boolean isValid(List<UUID> value, ConstraintValidatorContext context
    ) {
        if (value == null) {
            return true;
        }
        return new HashSet<>(value).size() == value.size();
    }
}
