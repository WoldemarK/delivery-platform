package com.kroon.its.order.service.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import com.kroon.its.order.service.entity.DeliveryType;
import com.kroon.its.order.service.entity.Order;
import com.kroon.its.order.service.entity.OrderItem;
import com.kroon.its.order.service.entity.outbox.OutboxMessage;
import com.kroon.its.order.service.entity.outbox.OutboxMessageStatus;
import com.kroon.its.order.service.entity.saga.SagaInstance;
import com.kroon.its.order.service.entity.saga.SagaStatus;
import com.kroon.its.order.service.entity.saga.SagaStep;
import com.kroon.its.order.service.entity.saga.SagaType;
import com.kroon.its.order.service.entity.saga.command.DeliveryReservationCommand;
import com.kroon.its.order.service.entity.saga.command.DeliveryReservationItem;
import com.kroon.its.order.service.mapper.OrderMapper;
import com.kroon.its.order.service.repository.OutboxMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutboxCommandServiceImplTest {

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private OutboxMessageRepository outboxMessageRepository;

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OutboxCommandServiceImpl service;

    @BeforeEach
    void setUp() {
        when(outboxMessageRepository.save(any(OutboxMessage.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shouldCreateAndSaveDeliveryReservationCommand(
    ) throws Exception {
        var testSaga = createSagaInstance();
        var testOrder = testSaga.getOrder();

        when(objectMapper.writeValueAsString(any(DeliveryReservationCommand.class)))
                .thenReturn("""
                        {
                            "orderId": "%s"
                        }
                        """.formatted(testOrder.getId()));

        var result = service.createDeliveryReservationCommand(testSaga);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getMessageType()).isEqualTo("DELIVERY_RESERVATION_COMMAND");
        assertThat(result.getMessageVersion()).isEqualTo(1);
        assertThat(result.getAggregateType()).isEqualTo("ORDER");
        assertThat(result.getAggregateId()).isEqualTo(testOrder.getId());
        assertThat(result.getSagaId()).isEqualTo(testSaga.getId());
        assertThat(result.getCorrelationId()).isEqualTo(testSaga.getId());
        assertThat(result.getCausationId()).isNull();
        assertThat(result.getSagaStep()).isEqualTo(SagaStep.RESERVE_DELIVERY);
        assertThat(result.getPayload()).contains(testOrder.getId().toString());
        assertThat(result.getStatus()).isEqualTo(OutboxMessageStatus.PENDING);
        assertThat(result.getAttempts()).isZero();
        assertThat(result.getOccurredAt()).isNotNull();

        verify(outboxMessageRepository).save(any(OutboxMessage.class));
    }

    @Test
    void shouldBuildCorrectDeliveryReservationCommand(
    ) throws Exception {
        var testSaga = createSagaInstance();
        var testOrder = testSaga.getOrder();

        mockOrderMapper();

        when(objectMapper.writeValueAsString(any(DeliveryReservationCommand.class)))
                .thenAnswer(invocation -> {
                    DeliveryReservationCommand command = invocation.getArgument(0);
                    return new ObjectMapper().writeValueAsString(command);
                });

        var result = service.createDeliveryReservationCommand(testSaga);

        JsonNode root = new ObjectMapper().readTree(result.getPayload());

        assertThat(root.get("orderId").asText()).isEqualTo(testOrder.getId().toString());
        assertThat(root.get("customerId").asText()).isEqualTo(testOrder.getCustomerId().toString());
        assertThat(root.get("deliveryType").asText()).isEqualTo(testOrder.getDeliveryType().name());
        assertThat(root.get("deliveryAddress").asText()).isEqualTo(testOrder.getDeliveryAddress());
        assertThat(root.get("deliveryCity").asText()).isEqualTo(testOrder.getDeliveryCity());
        assertThat(root.get("deliveryPostalCode").asText()).isEqualTo(testOrder.getDeliveryPostalCode());
        assertThat(root.get("deliveryCountryCode").asText()).isEqualTo(testOrder.getDeliveryCountryCode());
        assertThat(root.get("pickupPointId").asText()).isEqualTo(testOrder.getPickupPointId().toString());

        JsonNode items = root.get("items");

        assertThat(items).hasSize(testOrder.getItems().size());

        for (int i = 0; i < testOrder.getItems().size(); i++
        ) {
            OrderItem expected = testOrder.getItems().get(i);
            JsonNode actual = items.get(i);

            assertThat(actual.get("productId").asText()).isEqualTo(expected.getProductId().toString());
            assertThat(actual.get("itemName").asText()).isEqualTo(expected.getItemName());
            assertThat(actual.get("quantity").asInt()).isEqualTo(expected.getQuantity());
        }
    }

    @Test
    void shouldSerializeAndDeserializeDeliveryReservationCommand(
    ) throws Exception {
        var testSaga = createSagaInstance();
        var expectedOrder = testSaga.getOrder();

        mockOrderMapper();

        var realObjectMapper = JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .build();

        var realService = new OutboxCommandServiceImpl(
                realObjectMapper,
                outboxMessageRepository,
                orderMapper
        );

        var result = realService.createDeliveryReservationCommand(testSaga);

        var command = realObjectMapper.readValue(result.getPayload(), DeliveryReservationCommand.class);

        assertThat(command).isNotNull();
        assertThat(command.orderId()).isEqualTo(expectedOrder.getId());
        assertThat(command.customerId()).isEqualTo(expectedOrder.getCustomerId());
        assertThat(command.deliveryType()).isEqualTo(expectedOrder.getDeliveryType());
        assertThat(command.deliveryAddress()).isEqualTo(expectedOrder.getDeliveryAddress());
        assertThat(command.deliveryCity()).isEqualTo(expectedOrder.getDeliveryCity());
        assertThat(command.deliveryPostalCode()).isEqualTo(expectedOrder.getDeliveryPostalCode());
        assertThat(command.deliveryCountryCode()).isEqualTo(expectedOrder.getDeliveryCountryCode());
        assertThat(command.pickupPointId()).isEqualTo(expectedOrder.getPickupPointId());

        assertThat(command.items()).hasSize(expectedOrder.getItems().size());

        for (int i = 0; i < expectedOrder.getItems().size(); i++
        ) {
            OrderItem expected = expectedOrder.getItems().get(i);
            DeliveryReservationItem actual = command.items().get(i);

            assertThat(actual.productId()).isEqualTo(expected.getProductId());
            assertThat(actual.itemName()).isEqualTo(expected.getItemName());
            assertThat(actual.quantity()).isEqualTo(expected.getQuantity());
        }
    }

    @Test
    void shouldSetCorrectOutboxMetadata() throws Exception {
        var testSaga = createSagaInstance();

        when(objectMapper.writeValueAsString(any(DeliveryReservationCommand.class)))
                .thenReturn("{\"test\":true}");

        var result = service.createDeliveryReservationCommand(testSaga);

        assertThat(result.getAggregateType()).isEqualTo("ORDER");
        assertThat(result.getAggregateId()).isEqualTo(testSaga.getOrder().getId());
        assertThat(result.getSagaId()).isEqualTo(testSaga.getId());
        assertThat(result.getCorrelationId()).isEqualTo(testSaga.getId());
        assertThat(result.getSagaStep()).isEqualTo(SagaStep.RESERVE_DELIVERY);
        assertThat(result.getMessageType()).isEqualTo("DELIVERY_RESERVATION_COMMAND");
        assertThat(result.getStatus()).isEqualTo(OutboxMessageStatus.PENDING);
        assertThat(result.getAttempts()).isZero();
        assertThat(result.getCausationId()).isNull();
    }

    @Test
    void shouldGenerateUniqueMessageId() throws Exception {
        var testSaga = createSagaInstance();

        when(objectMapper.writeValueAsString(any(DeliveryReservationCommand.class))).thenReturn("{}");

        var first = service.createDeliveryReservationCommand(testSaga);
        var second = service.createDeliveryReservationCommand(testSaga);

        assertThat(first.getId()).isNotNull();
        assertThat(second.getId()).isNotNull();
        assertThat(first.getId()).isNotEqualTo(second.getId());
    }

    private void mockOrderMapper() {
        when(orderMapper.toDeliveryReservationItem(any(OrderItem.class)))
                .thenAnswer(invocation -> {
                    OrderItem item = invocation.getArgument(0);

                    return DeliveryReservationItem.builder()
                            .productId(item.getProductId())
                            .itemName(item.getItemName())
                            .quantity(item.getQuantity())
                            .build();
                });
    }

    private SagaInstance createSagaInstance() {
        var orderId = UUID.randomUUID();
        var customerId = UUID.randomUUID();
        var pickupPointId = UUID.randomUUID();

        var firstItem = OrderItem.builder()
                .productId(UUID.randomUUID())
                .itemName("Laptop")
                .quantity(2)
                .build();

        var secondItem = OrderItem.builder()
                .productId(UUID.randomUUID())
                .itemName("Mouse")
                .quantity(1)
                .build();

        var testOrder = Order.builder()
                .id(orderId)
                .customerId(customerId)
                .deliveryType(DeliveryType.HOME_DELIVERY)
                .deliveryAddress("Main Street 10")
                .deliveryCity("Amsterdam")
                .deliveryPostalCode("1012 AB")
                .deliveryCountryCode("NL")
                .pickupPointId(pickupPointId)
                .items(List.of(firstItem, secondItem))
                .build();

        return SagaInstance.builder()
                .id(UUID.randomUUID())
                .order(testOrder)
                .sagaType(SagaType.ORDER_CREATION)
                .sagaStatus(SagaStatus.DELIVERY_RESERVATION_PENDING)
                .sagaStep(SagaStep.RESERVE_DELIVERY)
                .build();
    }

}