package com.kroon.its.order.service.config.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = DeliveryDetailsValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDeliveryDetails {

    String message() default "Invalid delivery details";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
