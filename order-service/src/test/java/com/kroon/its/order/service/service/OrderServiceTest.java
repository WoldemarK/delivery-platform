//package com.kroon.its.order.service.service;
//
//import com.kroon.its.common.dto.catalog.PriceQuoteItemResponse;
//import com.kroon.its.common.dto.order.client.catalog.PriceQuoteResponse;
//import com.kroon.its.order.service.config.client.CatalogClient;
//import com.kroon.its.order.service.dto.CreateOrderRequest;
//import com.kroon.its.order.service.dto.OrderResponse;
//import com.kroon.its.order.service.entity.Order;
//import com.kroon.its.order.service.entity.OrderItem;
//import com.kroon.its.order.service.entity.saga.SagaInstance;
//import com.kroon.its.order.service.entity.saga.SagaStatus;
//import com.kroon.its.order.service.entity.saga.SagaStep;
//import com.kroon.its.order.service.entity.saga.SagaType;
//import com.kroon.its.order.service.exception.MixedCurrencyException;
//import com.kroon.its.order.service.mapper.OrderMapper;
//import com.kroon.its.order.service.repository.OrderRepository;
//import com.kroon.its.order.service.repository.SagaInstanceRepository;
//import com.kroon.its.order.service.service.impl.OrderServiceImpl;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Nested;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.junit.jupiter.params.ParameterizedTest;
//import org.junit.jupiter.params.provider.NullSource;
//import org.junit.jupiter.params.provider.ValueSource;
//import org.mapstruct.factory.Mappers;
//import org.mockito.ArgumentCaptor;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Spy;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import java.math.BigDecimal;
//import java.util.List;
//import java.util.UUID;
//
//import static com.kroon.its.order.service.entity.DeliveryType.PICKUP;
//import static org.assertj.core.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class OrderServiceTest {
//
//    private static final UUID CUSTOMER_ID = UUID.randomUUID();
//    private static final UUID PRODUCT_1 = UUID.randomUUID();
//    private static final UUID PRODUCT_2 = UUID.randomUUID();
//
//    @Mock
//    private OrderRepository orderRepository;
//
//    @Mock
//    private SagaInstanceRepository sagaInstanceRepository;
//
//    @Mock
//    private CatalogClient catalogClient;
//
//    @Spy
//    private OrderMapper orderMapper = Mappers.getMapper(OrderMapper.class);
//
//    @Mock
//    private OutboxCommandService outboxCommandService;
//
//    @InjectMocks
//    private OrderServiceImpl orderService;
//
//    private static CreateOrderRequest request(List<CreateOrderRequest.Item> items
//    ) {
//        return new CreateOrderRequest(
//                CUSTOMER_ID,
//                PICKUP,
//                UUID.randomUUID(),
//                "Main street 1",
//                "Amsterdam",
//                "1000AA",
//                "NL",
//                items
//        );
//
//    }
//
//    private static CreateOrderRequest.Item item(UUID productId,
//                                               Integer quantity
//    ) {
//        return new CreateOrderRequest.Item(productId, quantity);
//    }
//
//    private static PriceQuoteItemResponse quoteItem(UUID productId,
//                                                    String name,
//                                                    String price,
//                                                    String currency
//    ) {
//        return new PriceQuoteItemResponse(
//                productId,
//                name,
//                price == null ? null : new BigDecimal(price),
//                currency
//        );
//    }
//
//    private static com.kroon.its.common.dto.order.client.catalog.PriceQuoteResponse quote(PriceQuoteItemResponse... items
//    ) {
//        return new PriceQuoteResponse(List.of(items));
//    }
//
//    @BeforeEach
//    void setUp(
//    ) {
//        org.mockito.Mockito.lenient()
//                .when(orderRepository.save(any(Order.class)))
//                .thenAnswer(inv -> {
//                    Order order = inv.getArgument(0);
//                    order.setId(UUID.randomUUID());
//                    return order;
//                });
//    }
//
//    @Nested
//    class Success {
//
//        @Test
//        void createsOrderWithSingleItem() {
//            when(catalogClient.getPriceQuote(any()))
//                    .thenReturn(quote(quoteItem(PRODUCT_1, "Laptop", "100.50", "EUR")));
//
//            OrderResponse response = orderService.createOrder(request(List.of(item(PRODUCT_1, 2))));
//
//            assertThat(response).isNotNull();
//
//            Order saved = captureSavedOrder();
//
//            assertThat(saved.getCustomerId()).isEqualTo(CUSTOMER_ID);
//            assertThat(saved.getCurrency()).isEqualTo("EUR");
//            assertThat(saved.getDeliveryAddress()).isEqualTo("Main street 1");
//            assertThat(saved.getDeliveryCity()).isEqualTo("Amsterdam");
//            assertThat(saved.getDeliveryPostalCode()).isEqualTo("1000AA");
//            assertThat(saved.getDeliveryCountryCode()).isEqualTo("NL");
//            assertThat(saved.getTotalAmount()).isEqualByComparingTo("201.00");
//
//            OrderItem savedItem = saved.getItems().get(0);
//            assertThat(savedItem.getProductId()).isEqualTo(PRODUCT_1);
//            assertThat(savedItem.getItemName()).isEqualTo("Laptop");
//            assertThat(savedItem.getQuantity()).isEqualTo(2);
//            assertThat(savedItem.getUnitPrice()).isEqualByComparingTo("100.50");
//            assertThat(savedItem.getPosition()).isZero();
//
//            ArgumentCaptor<SagaInstance> sagaCaptor = ArgumentCaptor.forClass(SagaInstance.class);
//
//            verify(sagaInstanceRepository, times(1)).save(sagaCaptor.capture());
//
//            SagaInstance savedSaga = sagaCaptor.getValue();
//
//            assertThat(savedSaga.getOrder()).isNotNull();
//            assertThat(savedSaga.getOrder().getId()).isEqualTo(saved.getId());
//
//            assertThat(savedSaga.getSagaType()).isEqualTo(SagaType.ORDER_CREATION);
//            assertThat(savedSaga.getSagaStatus()).isEqualTo(SagaStatus.STARTED);
//            assertThat(savedSaga.getSagaStep()).isEqualTo(SagaStep.RESERVE_DELIVERY);
//        }
//
//        @Test
//        void calculatesTotalAndPositionsForMultipleItems() {
//            when(catalogClient.getPriceQuote(any())).thenReturn(quote(
//                    quoteItem(PRODUCT_1, "Laptop", "10.00", "EUR"),
//                    quoteItem(PRODUCT_2, "Mouse", "2.50", "EUR")
//            ));
//
//            orderService.createOrder(request(List.of(item(PRODUCT_1, 3), item(PRODUCT_2, 4))));
//
//            Order saved = captureSavedOrder();
//
//            assertThat(saved.getTotalAmount()).isEqualByComparingTo("40.00");
//            assertThat(saved.getItems().get(0).getProductId()).isEqualTo(PRODUCT_1);
//            assertThat(saved.getItems().get(0).getPosition()).isZero();
//            assertThat(saved.getItems().get(1).getProductId()).isEqualTo(PRODUCT_2);
//            assertThat(saved.getItems().get(1).getPosition()).isEqualTo(1);
//        }
//
//        @Test
//        void usesQuoteOrderIndependentMatching() {
//            when(catalogClient.getPriceQuote(any())).thenReturn(quote(
//                    quoteItem(PRODUCT_2, "Mouse", "2.50", "EUR"),
//                    quoteItem(PRODUCT_1, "Laptop", "10.00", "EUR")
//            ));
//
//            orderService.createOrder(request(List.of(item(PRODUCT_1, 1), item(PRODUCT_2, 1))));
//
//            Order saved = captureSavedOrder();
//            assertThat(saved.getItems().get(0).getItemName()).isEqualTo("Laptop");
//            assertThat(saved.getItems().get(1).getItemName()).isEqualTo("Mouse");
//        }
//
//        @Test
//        void allowsZeroPrice() {
//            when(catalogClient.getPriceQuote(any()))
//                    .thenReturn(quote(quoteItem(PRODUCT_1, "Gift", "0.00", "EUR")));
//
//            assertThatCode(() -> orderService.createOrder(request(List.of(item(PRODUCT_1, 5)))))
//                    .doesNotThrowAnyException();
//
//            assertThat(captureSavedOrder().getTotalAmount()).isEqualByComparingTo("0.00");
//        }
//    }
//
//    @Nested
//    class RequestValidation {
//
//        @Test
//        void throwsWhenRequestIsNull(
//        ) {
//            assertThatThrownBy(() -> orderService.createOrder(null))
//                    .isInstanceOf(NullPointerException.class)
//                    .hasMessage("Order request must not be null");
//
//            verifyNoInteractions(catalogClient, orderRepository);
//        }
//
//        @Test
//        void throwsWhenItemsAreNull(
//        ) {
//            assertThatThrownBy(() -> orderService.createOrder(request(null)))
//                    .isInstanceOf(NullPointerException.class)
//                    .hasMessage("Order items must not be null");
//
//            verifyNoInteractions(catalogClient, orderRepository);
//        }
//
//        @Test
//        void throwsWhenItemsAreEmpty(
//        ) {
//            assertThatThrownBy(() -> orderService.createOrder(request(List.of())))
//                    .isInstanceOf(IllegalArgumentException.class)
//                    .hasMessage("Order must contain at least one item");
//
//            verifyNoInteractions(catalogClient, orderRepository);
//        }
//
//        @Test
//        void throwsWhenProductIdIsNull(
//        ) {
//            assertThatThrownBy(() -> orderService.createOrder(request(List.of(item(null, 1)))))
//                    .isInstanceOf(NullPointerException.class)
//                    .hasMessage("Product ID must not be null");
//
//            verifyNoInteractions(catalogClient, orderRepository);
//        }
//
//        @ParameterizedTest
//        @NullSource
//        @ValueSource(ints = {0, -1, -100})
//        void throwsWhenQuantityIsNullOrNotPositive(Integer quantity
//        ) {
//            assertThatThrownBy(() -> orderService.createOrder(request(List.of(item(PRODUCT_1, quantity)))))
//                    .isInstanceOf(IllegalArgumentException.class)
//                    .hasMessage("Product quantity must be greater than zero");
//
//            verifyNoInteractions(catalogClient, orderRepository);
//        }
//
//        @Test
//        void throwsWhenProductIdsAreDuplicated(
//        ) {
//            assertThatThrownBy(() -> orderService.createOrder(request(List.of(
//                    item(PRODUCT_1, 1),
//                    item(PRODUCT_1, 2)
//            ))))
//                    .isInstanceOf(IllegalArgumentException.class)
//                    .hasMessage("Order contains duplicate product IDs");
//
//            verifyNoInteractions(catalogClient, orderRepository);
//        }
//    }
//
//    @Nested
//    class CatalogResponseValidation {
//
//        private final CreateOrderRequest validRequest = request(List.of(item(PRODUCT_1, 1)));
//
//        @Test
//        void throwsWhenQuoteIsNull(
//        ) {
//            when(catalogClient.getPriceQuote(any())).thenReturn(null);
//
//            assertThatThrownBy(() -> orderService.createOrder(validRequest))
//                    .isInstanceOf(NullPointerException.class)
//                    .hasMessage("Catalog returned null price quote");
//
//            verify(orderRepository, never()).save(any());
//        }
//
//        @Test
//        void throwsWhenQuoteItemsAreNull(
//        ) {
//            when(catalogClient.getPriceQuote(any())).thenReturn(new PriceQuoteResponse(null));
//
//            assertThatThrownBy(() -> orderService.createOrder(validRequest))
//                    .isInstanceOf(NullPointerException.class)
//                    .hasMessage("Catalog returned null price quote items");
//
//            verify(orderRepository, never()).save(any());
//        }
//
//        @Test
//        void throwsWhenQuoteIsEmpty(
//        ) {
//            when(catalogClient.getPriceQuote(any())).thenReturn(new PriceQuoteResponse(List.of()));
//
//            assertThatThrownBy(() -> orderService.createOrder(validRequest))
//                    .isInstanceOf(IllegalStateException.class)
//                    .hasMessage("Catalog returned an empty price quote");
//
//            verify(orderRepository, never()).save(any());
//        }
//
//        @Test
//        void throwsWhenQuoteMissesRequestedProduct(
//        ) {
//            when(catalogClient.getPriceQuote(any()))
//                    .thenReturn(quote(quoteItem(PRODUCT_1, "Laptop", "10.00", "EUR")));
//
//            CreateOrderRequest twoItems = request(List.of(item(PRODUCT_1, 1), item(PRODUCT_2, 1)));
//
//            assertThatThrownBy(() -> orderService.createOrder(twoItems))
//                    .isInstanceOf(IllegalStateException.class)
//                    .hasMessage("Catalog response does not match requested products");
//
//            verify(orderRepository, never()).save(any());
//        }
//
//        @Test
//        void throwsWhenQuoteContainsUnrequestedProduct(
//        ) {
//            when(catalogClient.getPriceQuote(any())).thenReturn(quote(
//                    quoteItem(PRODUCT_1, "Laptop", "10.00", "EUR"),
//                    quoteItem(PRODUCT_2, "Mouse", "2.50", "EUR")
//            ));
//
//            assertThatThrownBy(() -> orderService.createOrder(validRequest))
//                    .isInstanceOf(IllegalStateException.class)
//                    .hasMessage("Catalog response does not match requested products");
//
//            verify(orderRepository, never()).save(any());
//        }
//
//        @Test
//        void throwsWhenQuoteContainsDuplicateProducts(
//        ) {
//            when(catalogClient.getPriceQuote(any())).thenReturn(quote(
//                    quoteItem(PRODUCT_1, "Laptop", "10.00", "EUR"),
//                    quoteItem(PRODUCT_1, "Laptop", "10.00", "EUR")
//            ));
//            assertThatThrownBy(() -> orderService.createOrder(validRequest))
//                    .isInstanceOf(IllegalStateException.class)
//                    .hasMessageContaining("Duplicate key");
//
//            verify(orderRepository, never()).save(any());
//        }
//
//        @ParameterizedTest
//        @NullSource
//        @ValueSource(strings = {"", "   "})
//        void throwsWhenCurrencyIsNullOrBlank(String currency
//        ) {
//            when(catalogClient.getPriceQuote(any()))
//                    .thenReturn(quote(quoteItem(PRODUCT_1, "Laptop", "10.00", currency)));
//
//            assertThatThrownBy(() -> orderService.createOrder(validRequest))
//                    .isInstanceOf(IllegalStateException.class)
//                    .hasMessage("Catalog returned product without currency: " + PRODUCT_1);
//
//            verify(orderRepository, never()).save(any());
//        }
//
//        @Test
//        void throwsWhenCurrenciesAreMixed(
//        ) {
//            when(catalogClient.getPriceQuote(any())).thenReturn(quote(
//                    quoteItem(PRODUCT_1, "Laptop", "10.00", "EUR"),
//                    quoteItem(PRODUCT_2, "Mouse", "2.50", "USD")
//            ));
//
//            CreateOrderRequest twoItems = request(List.of(item(PRODUCT_1, 1), item(PRODUCT_2, 1)));
//
//            assertThatThrownBy(() -> orderService.createOrder(twoItems))
//                    .isInstanceOf(MixedCurrencyException.class)
//                    .hasMessage("Order items must have the same currency");
//
//            verify(orderRepository, never()).save(any());
//        }
//
//        @Test
//        void throwsWhenUnitPriceIsNull(
//        ) {
//            when(catalogClient.getPriceQuote(any()))
//                    .thenReturn(quote(quoteItem(PRODUCT_1, "Laptop", null, "EUR")));
//
//            assertThatThrownBy(() -> orderService.createOrder(validRequest))
//                    .isInstanceOf(NullPointerException.class)
//                    .hasMessage("Product unit price must not be null");
//
//            verify(orderRepository, never()).save(any());
//        }
//
//        @Test
//        void throwsWhenUnitPriceIsNegative(
//        ) {
//            when(catalogClient.getPriceQuote(any()))
//                    .thenReturn(quote(quoteItem(PRODUCT_1, "Laptop", "-0.01", "EUR")));
//
//            assertThatThrownBy(() -> orderService.createOrder(validRequest))
//                    .isInstanceOf(IllegalStateException.class)
//                    .hasMessage("Product price cannot be negative: " + PRODUCT_1);
//
//            verify(orderRepository, never()).save(any());
//        }
//    }
//
//    @Test
//    void propagatesCatalogClientFailure(
//    ) {
//        when(catalogClient.getPriceQuote(any())).thenThrow(new RuntimeException("catalog unavailable"));
//
//        assertThatThrownBy(() -> orderService.createOrder(request(List.of(item(PRODUCT_1, 1)))))
//                .isInstanceOf(RuntimeException.class)
//                .hasMessage("catalog unavailable");
//
//        verify(orderRepository, never()).save(any());
//    }
//
//    @Test
//    void propagatesRepositoryFailure(
//    ) {
//        when(catalogClient.getPriceQuote(any()))
//                .thenReturn(quote(quoteItem(PRODUCT_1, "Laptop", "10.00", "EUR")));
//        when(orderRepository.save(any(Order.class))).thenThrow(new RuntimeException("db error"));
//
//        assertThatThrownBy(() -> orderService.createOrder(request(List.of(item(PRODUCT_1, 1)))))
//                .isInstanceOf(RuntimeException.class)
//                .hasMessage("db error");
//    }
//
//    private Order captureSavedOrder() {
//        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
//        verify(orderRepository).save(captor.capture());
//        return captor.getValue();
//    }
//}