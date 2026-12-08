package com.kroon.its.order.service.client.catalog;

import com.kroon.its.common.dto.order.client.catalog.PriceQuoteRequest;
import com.kroon.its.common.dto.order.client.catalog.PriceQuoteResponse;
import com.kroon.its.order.service.config.client.CatalogClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class CatalogClientTest {

    private static final String BASE_URL = "http://localhost:8083";

    private MockRestServiceServer server;
    private CatalogClient catalogClient;

    @BeforeEach
    void setUp(
    ) {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);

        server = MockRestServiceServer.bindTo(builder).build();

        catalogClient = new CatalogClient(builder.build());
    }

    @Test
    void shouldGetPriceQuote(
    ) {
        var productId1 = UUID.randomUUID();
        var productId2 = UUID.randomUUID();

        var request = new PriceQuoteRequest(List.of(productId1, productId2));

        String responseJson = """
                {
                    "items": [
                        {
                            "productId": "%s",
                            "productName": "iPhone 16",
                            "unitPrice": 999.99,
                            "currency": "USD"
                        },
                        {
                            "productId": "%s",
                            "productName": "MacBook Pro",
                            "unitPrice": 2499.99,
                            "currency": "USD"
                        }
                    ]
                }
                """.formatted(productId1, productId2);

        server.expect(requestTo(BASE_URL + "/api/v1/products/price-quote"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {
                            "productIds": ["%s", "%s"]
                        }
                        """.formatted(productId1, productId2)))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        PriceQuoteResponse response = catalogClient.getPriceQuote(request);

        assertNotNull(response);
        assertNotNull(response.items());
        assertEquals(2, response.items().size());

        var firstItem = response.items().get(0);

        assertEquals(productId1, firstItem.productId());
        assertEquals("iPhone 16", firstItem.productName());
        assertEquals(new BigDecimal("999.99"), firstItem.unitPrice());
        assertEquals("USD", firstItem.currency());

        var secondItem = response.items().get(1);

        assertEquals(productId2, secondItem.productId());
        assertEquals("MacBook Pro", secondItem.productName());
        assertEquals(new BigDecimal("2499.99"), secondItem.unitPrice());
        assertEquals("USD", secondItem.currency());

        server.verify();
    }

    @Test
    void shouldReturnEmptyItemsWhenCatalogReturnsEmptyList(
    ) {

        var request = new PriceQuoteRequest(List.of());

        server.expect(requestTo(BASE_URL + "/api/v1/products/price-quote"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                        {
                            "items": []
                        }
                        """, MediaType.APPLICATION_JSON));

        var response = catalogClient.getPriceQuote(request);

        assertNotNull(response);
        assertNotNull(response.items());
        assertTrue(response.items().isEmpty());

        server.verify();
    }

    @Test
    void shouldThrowExceptionWhenCatalogReturnsServerError(
    ) {

        var request = new PriceQuoteRequest(List.of(UUID.randomUUID()));

        server.expect(requestTo(BASE_URL + "/api/v1/products/price-quote"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.BAD_GATEWAY));

        assertThrows(
                org.springframework.web.client.HttpServerErrorException.class,
                () -> catalogClient.getPriceQuote(request)
        );

        server.verify();
    }
}