package com.kroon.its.common.dto.catalog.conf;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.lang.annotation.*;

@NotNull(message = "Price is required")
@DecimalMin(value = "0.00", message = "Price must be greater than or equal to zero")
@Digits(integer = 10, fraction = 2,
        message = "Price must have no more than 10 integer and 2 fractional digits")
@Documented
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface Price {
    String message() default "Invalid price";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
