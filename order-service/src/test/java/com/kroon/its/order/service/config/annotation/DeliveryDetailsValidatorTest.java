
package com.kroon.its.order.service.config.annotation;

import com.kroon.its.order.service.dto.CreateOrderRequest;
import com.kroon.its.order.service.entity.DeliveryType;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class DeliveryDetailsValidatorTest {

    private final DeliveryDetailsValidator validator = new DeliveryDetailsValidator();

    @Mock
    private ConstraintValidatorContext context;

    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder violationBuilder;

    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder.NodeBuilderCustomizableContext nodeBuilder;

    @Test
    void shouldReturnTrueForValidPickupWithoutDeliveryAddress(
    ) {
        CreateOrderRequest request = request(
                DeliveryType.PICKUP,
                UUID.randomUUID(),
                null,
                null,
                null,
                null
        );

        assertTrue(validator.isValid(request, context));

        verifyNoInteractions(context);
    }

    @Test
    void shouldReturnFalseWhenPickupPointIsNull(
    ) {
        mockConstraintViolation();

        CreateOrderRequest request = request(
                DeliveryType.PICKUP,
                null,
                null,
                null,
                null,
                null
        );

        assertFalse(validator.isValid(request, context));

        verifyViolation("pickupPointId");
    }

    @Test
    void shouldReturnFalseWhenDeliveryAddressSpecifiedForPickup(
    ) {
        mockConstraintViolation();

        CreateOrderRequest request = request(
                DeliveryType.PICKUP,
                UUID.randomUUID(),
                "Helsinki, Street 1",
                null,
                null,
                null
        );

        assertFalse(validator.isValid(request, context));

        verifyViolation("deliveryAddress");
    }

    @Test
    void shouldReturnTrueForValidHomeDeliveryWithoutPostalCode(
    ) {
        CreateOrderRequest request = request(
                DeliveryType.HOME_DELIVERY,
                null,
                "Mannerheimintie 1",
                "Helsinki",
                null,
                "FI"
        );

        assertTrue(validator.isValid(request, context));

        verifyNoInteractions(context);
    }

    @Test
    void shouldReturnFalseWhenPickupPointSpecifiedForHomeDelivery(
    ) {
        mockConstraintViolation();

        CreateOrderRequest request = request(
                com.kroon.its.order.service.entity.DeliveryType.HOME_DELIVERY,
                UUID.randomUUID(),
                "Street 1",
                "Helsinki",
                null,
                "FI"
        );

        assertFalse(validator.isValid(request, context));

        verifyViolation("pickupPointId");
    }

    @Test
    void shouldReturnFalseWhenDeliveryAddressIsNull(
    ) {
        mockConstraintViolation();

        CreateOrderRequest request = request(
                com.kroon.its.order.service.entity.DeliveryType.HOME_DELIVERY,
                null,
                null,
                "Helsinki",
                null,
                "FI"
        );

        assertFalse(validator.isValid(request, context));

        verifyViolation("deliveryAddress");
    }

    @Test
    void shouldReturnFalseWhenDeliveryAddressIsBlank(
    ) {
        mockConstraintViolation();

        CreateOrderRequest request = request(
                DeliveryType.HOME_DELIVERY,
                null,
                "   ",
                "Helsinki",
                null,
                "FI"
        );

        assertFalse(validator.isValid(request, context));

        verifyViolation("deliveryAddress");
    }

    @Test
    void shouldReturnFalseWhenDeliveryCityIsNull(
    ) {
        mockConstraintViolation();

        CreateOrderRequest request = request(
                DeliveryType.HOME_DELIVERY,
                null,
                "Street 1",
                null,
                null,
                "FI"
        );

        assertFalse(validator.isValid(request, context));

        verifyViolation("deliveryCity");
    }

    @Test
    void shouldReturnFalseWhenDeliveryCityIsBlank(
    ) {
        mockConstraintViolation();

        CreateOrderRequest request = request(
                DeliveryType.HOME_DELIVERY,
                null,
                "Street 1",
                "   ",
                null,
                "FI"
        );

        assertFalse(validator.isValid(request, context));

        verifyViolation("deliveryCity");
    }

    @Test
    void shouldReturnFalseWhenCountryCodeIsNull(
    ) {
        mockConstraintViolation();

        CreateOrderRequest request = request(
                DeliveryType.HOME_DELIVERY,
                null,
                "Street 1",
                "Helsinki",
                null,
                null
        );

        assertFalse(validator.isValid(request, context));

        verifyViolation("deliveryCountryCode");
    }

    @Test
    void shouldReturnFalseWhenCountryCodeIsBlank(
    ) {
        mockConstraintViolation();

        CreateOrderRequest request = request(
                DeliveryType.HOME_DELIVERY,
                null,
                "Street 1",
                "Helsinki",
                null,
                "   "
        );

        assertFalse(validator.isValid(request, context));

        verifyViolation("deliveryCountryCode");
    }

    @Test
    void shouldReturnFalseWhenAllDeliveryFieldsAreMissing(
    ) {
        mockConstraintViolation();

        CreateOrderRequest request = request(
                DeliveryType.HOME_DELIVERY,
                null,
                null,
                null,
                null,
                null
        );

        assertFalse(validator.isValid(request, context));

        verify(context, times(3)).buildConstraintViolationWithTemplate(anyString());
    }

    @Test
    void shouldReturnTrueWhenRequestIsNull(
    ) {
        assertTrue(validator.isValid(null, context));

        verifyNoInteractions(context);
    }

    @Test
    void shouldReturnTrueWhenDeliveryTypeIsNull(
    ) {
        CreateOrderRequest request = request(
                null,
                null,
                null,
                null,
                null,
                null
        );

        assertTrue(validator.isValid(request, context));

        verifyNoInteractions(context);
    }


    private void mockConstraintViolation(
    ) {
        when(context.buildConstraintViolationWithTemplate(anyString())).thenReturn(violationBuilder);
        when(violationBuilder.addPropertyNode(anyString())).thenReturn(nodeBuilder);
        when(nodeBuilder.addConstraintViolation()).thenReturn(context);
    }

    private void verifyViolation(String property
    ) {
        verify(context).disableDefaultConstraintViolation();
        verify(context).buildConstraintViolationWithTemplate(anyString());
        verify(violationBuilder).addPropertyNode(property);
        verify(nodeBuilder).addConstraintViolation();
    }

    private CreateOrderRequest request(DeliveryType deliveryType,
                                       UUID pickupPointId,
                                       String deliveryAddress,
                                       String deliveryCity,
                                       String deliveryPostalCode,
                                       String deliveryCountryCode
    ) {
        return CreateOrderRequest.builder()
                .deliveryType(deliveryType)
                .pickupPointId(pickupPointId)
                .deliveryAddress(deliveryAddress)
                .deliveryCity(deliveryCity)
                .deliveryPostalCode(deliveryPostalCode)
                .deliveryCountryCode(deliveryCountryCode)
                .build();
    }
}
