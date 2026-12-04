package com.kroon.its.order.service.config.annotation;

import com.kroon.its.order.service.dto.CreateOrderRequest;
import com.kroon.its.order.service.entity.DeliveryType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.validation.ConstraintValidatorContext;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;


@ExtendWith(MockitoExtension.class)
class DeliveryDetailsValidatorTest {

    private final DeliveryDetailsValidator validator =
            new DeliveryDetailsValidator();

    @Mock
    private ConstraintValidatorContext context;

    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder violationBuilder;

    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder.NodeBuilderCustomizableContext nodeBuilder;

    @BeforeEach
    void setUp() {
        when(context.buildConstraintViolationWithTemplate(anyString())).thenReturn(violationBuilder);
        when(violationBuilder.addPropertyNode(anyString())).thenReturn(nodeBuilder);
        when(nodeBuilder.addConstraintViolation()).thenReturn(context);
    }

    @Test
    void shouldReturnFalseWhenPickupPointIsNull(
    ) {
        CreateOrderRequest request = request(
                DeliveryType.PICKUP,
                null,
                null, null, null
        );
        assertFalse(validator.isValid(request, context));

        verifyViolation("pickupPointId");
    }

    @Test
    void shouldReturnFalseWhenDeliveryAddressSpecifiedForPickup(
    ) {
        CreateOrderRequest request = request(
                DeliveryType.PICKUP,
                UUID.randomUUID(),
                "Helsinki, Street 1",
                null,
                null
        );

        assertFalse(validator.isValid(request, context));

        verifyViolation("deliveryAddress");
    }

    @Test
    void shouldReturnFalseWhenPickupPointSpecifiedForHomeDelivery(
    ) {
        CreateOrderRequest request = request(
                DeliveryType.HOME_DELIVERY,
                UUID.randomUUID(),
                "Street 1",
                "Helsinki",
                "FI"
        );

        assertFalse(validator.isValid(request, context));

        verifyViolation("pickupPointId");
    }

    @Test
    void shouldReturnFalseWhenDeliveryAddressIsNull(
    ) {
        CreateOrderRequest request = request(
                DeliveryType.HOME_DELIVERY,
                null,
                null,
                "Helsinki",
                "FI"
        );

        assertFalse(validator.isValid(request, context));

        verifyViolation("deliveryAddress");
    }

    @Test
    void shouldReturnFalseWhenDeliveryAddressIsBlank(
    ) {
        CreateOrderRequest request = request(
                DeliveryType.HOME_DELIVERY,
                null,
                "   ",
                "Helsinki",
                "FI"
        );

        assertFalse(validator.isValid(request, context));

        verifyViolation("deliveryAddress");
    }

    @Test
    void shouldReturnFalseWhenDeliveryCityIsNull(
    ) {
        CreateOrderRequest request = request(
                DeliveryType.HOME_DELIVERY,
                null,
                "Street 1",
                null,
                "FI"
        );

        assertFalse(validator.isValid(request, context));

        verifyViolation("deliveryCity");
    }

    @Test
    void shouldReturnFalseWhenDeliveryCityIsBlank(
    ) {
        CreateOrderRequest request = request(
                DeliveryType.HOME_DELIVERY,
                null,
                "Street 1",
                "   ",
                "FI"
        );

        assertFalse(validator.isValid(request, context));

        verifyViolation("deliveryCity");
    }

    @Test
    void shouldReturnFalseWhenCountryCodeIsNull(
    ) {
        CreateOrderRequest request = request(
                DeliveryType.HOME_DELIVERY,
                null,
                "Street 1",
                "Helsinki",
                null
        );

        assertFalse(validator.isValid(request, context));

        verifyViolation("deliveryCountryCode");
    }

    @Test
    void shouldReturnFalseWhenCountryCodeIsBlank(
    ) {
        CreateOrderRequest request = request(
                DeliveryType.HOME_DELIVERY,
                null,
                "Street 1",
                "Helsinki",
                "   "
        );

        assertFalse(validator.isValid(request, context));

        verifyViolation("deliveryCountryCode");
    }

    @Test
    void shouldReturnFalseWhenAllDeliveryFieldsAreMissing(
    ) {
        CreateOrderRequest request = request(
                DeliveryType.HOME_DELIVERY,
                null,
                null,
                null,
                null
        );

        assertFalse(validator.isValid(request, context));

        verify(context, times(3)).buildConstraintViolationWithTemplate(anyString());
    }


    private CreateOrderRequest request(DeliveryType deliveryType,
                                       UUID pickupPointId,
                                       String deliveryAddress,
                                       String deliveryCity,
                                       String deliveryCountryCode
    ) {
        return CreateOrderRequest.builder()
                .deliveryType(deliveryType)
                .pickupPointId(pickupPointId)
                .deliveryAddress(deliveryAddress)
                .deliveryCity(deliveryCity)
                .deliveryCountryCode(deliveryCountryCode)
                .build();
    }

    private void verifyViolation(String property
    ) {
        verify(context).buildConstraintViolationWithTemplate(anyString());
        verify(violationBuilder).addPropertyNode(property);
        verify(nodeBuilder).addConstraintViolation();
    }
}