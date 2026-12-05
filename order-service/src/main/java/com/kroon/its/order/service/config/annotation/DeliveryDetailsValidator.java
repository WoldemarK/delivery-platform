package com.kroon.its.order.service.config.annotation;

import com.kroon.its.order.service.dto.CreateOrderRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DeliveryDetailsValidator implements
        ConstraintValidator<ValidDeliveryDetails, CreateOrderRequest> {

    @Override
    public boolean isValid(CreateOrderRequest request, ConstraintValidatorContext context
    ) {
        if (request == null || request.deliveryType() == null) {
            return true;
        }

        return switch (request.deliveryType()) {
            case PICKUP -> validatePickup(request, context);
            case HOME_DELIVERY -> validateDelivery(request, context);
        };
    }

    private boolean validatePickup(CreateOrderRequest request, ConstraintValidatorContext context
    ) {
        boolean valid = true;

        if (request.deliveryAddress() != null) {
            addViolation(context, "deliveryAddress",
                    "Delivery address must not be specified for PICKUP");
            valid = false;
        }

        if (request.deliveryCity() != null) {
            addViolation(context, "deliveryCity",
                    "Delivery city must not be specified for PICKUP");
            valid = false;
        }

        if (request.deliveryPostalCode() != null) {
            addViolation(context, "deliveryPostalCode",
                    "Postal code must not be specified for PICKUP");
            valid = false;
        }

        if (request.deliveryCountryCode() != null) {
            addViolation(context, "deliveryCountryCode",
                    "Country code must not be specified for PICKUP");
            valid = false;
        }

        return valid;
    }

    private boolean validateDelivery(CreateOrderRequest request, ConstraintValidatorContext context
    ) {
        boolean valid = true;

        if (request.pickupPointId() != null) {
            addViolation(context, "pickupPointId", "Pickup point must not be specified for DELIVERY");
            valid = false;
        }

        if (request.deliveryAddress() == null || request.deliveryAddress().isBlank()) {
            addViolation(context, "deliveryAddress", "Delivery address is required");
            valid = false;
        }

        if (request.deliveryCity() == null || request.deliveryCity().isBlank()) {
            addViolation(context, "deliveryCity", "Delivery city is required");
            valid = false;
        }

        if (request.deliveryCountryCode() == null || request.deliveryCountryCode().isBlank()) {
            addViolation(context, "deliveryCountryCode", "Country code is required");
            valid = false;
        }

        return valid;
    }

    private boolean hasDeliveryAddress(CreateOrderRequest request) {
        return request.deliveryAddress() != null
                || request.deliveryCity() != null
                || request.deliveryPostalCode() != null
                || request.deliveryCountryCode() != null;
    }

    private void addViolation(ConstraintValidatorContext context, String property, String message
    ) {
        context.disableDefaultConstraintViolation();

        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(property)
                .addConstraintViolation();
    }
}
