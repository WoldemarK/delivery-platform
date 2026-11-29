package com.kroon.its.common.dto.catalog.conf;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(
        {
                ElementType.FIELD,
                ElementType.PARAMETER,
                ElementType.RECORD_COMPONENT
        }
)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UniqueProductIdsValidator.class)
public @interface UniqueProductIds {

    String message() default "Product IDs must be unique";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
