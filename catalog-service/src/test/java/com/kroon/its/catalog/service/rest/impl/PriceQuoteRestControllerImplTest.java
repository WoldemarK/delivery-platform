package com.kroon.its.catalog.service.rest.impl;

import com.kroon.its.catalog.service.service.PriceQuoteService;
import com.kroon.its.common.dto.catalog.PriceQuoteItemResponse;
import com.kroon.its.common.dto.catalog.PriceQuoteRequest;
import com.kroon.its.common.dto.catalog.PriceQuoteResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.mockito.ArgumentCaptor;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(PriceQuoteRestControllerImpl.class)
class PriceQuoteRestControllerImplTest {

    private static final String URL = "/api/v1/products/price-quote";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PriceQuoteService priceQuoteService;

    @Test
    @DisplayName("Should return price quote for valid product IDs")
    void shouldReturnPriceQuote(
    ) throws Exception {

        var productId1 = UUID.randomUUID();
        var productId2 = UUID.randomUUID();

        var request = new PriceQuoteRequest(List.of(productId1, productId2));

        var response = new PriceQuoteResponse(List.of(
                PriceQuoteItemResponse.builder()
                        .productId(productId1)
                        .productName("iPhone 15")
                        .unitPrice(new BigDecimal("999.99"))
                        .currency("USD")
                        .build(),
                PriceQuoteItemResponse.builder()
                        .productId(productId2)
                        .productName("Samsung Galaxy")
                        .unitPrice(new BigDecimal("799.99"))
                        .currency("USD")
                        .build()
        )
        );

        when(priceQuoteService.getPriceQuote(any(PriceQuoteRequest.class))).thenReturn(response);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].productId").value(productId1.toString()))
                .andExpect(jsonPath("$.items[0].productName").value("iPhone 15"))
                .andExpect(jsonPath("$.items[0].unitPrice").value(999.99))
                .andExpect(jsonPath("$.items[0].currency").value("USD"))
                .andExpect(jsonPath("$.items[1].productId").value(productId2.toString()))
                .andExpect(jsonPath("$.items[1].productName").value("Samsung Galaxy"))
                .andExpect(jsonPath("$.items[1].unitPrice").value(799.99))
                .andExpect(jsonPath("$.items[1].currency").value("USD"));

        var captor = ArgumentCaptor.forClass(PriceQuoteRequest.class);

        verify(priceQuoteService).getPriceQuote(captor.capture());

        assertThat(captor.getValue().productIds()).containsExactly(productId1, productId2);
    }

    @Test
    @DisplayName("Should return empty items when service returns empty response")
    void shouldReturnEmptyItems(
    ) throws Exception {

        var productId = UUID.randomUUID();

        when(priceQuoteService.getPriceQuote(any(PriceQuoteRequest.class)))
                .thenReturn(new PriceQuoteResponse(List.of()));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "productIds": ["%s"]
                                }
                                """.formatted(productId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items").isEmpty());

        verify(priceQuoteService).getPriceQuote(any(PriceQuoteRequest.class));
    }

    @Test
    @DisplayName("Should return 400 when product IDs are empty")
    void shouldReturnBadRequestWhenProductIdsAreEmpty(
    ) throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "productIds": []
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(priceQuoteService);
    }

    @Test
    @DisplayName("Should return 400 when product IDs are null")
    void shouldReturnBadRequestWhenProductIdsAreNull(
    ) throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "productIds": [null]
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(priceQuoteService);
    }

    @Test
    @DisplayName("Should return 400 when product IDs contain duplicates")
    void shouldReturnBadRequestWhenProductIdsContainDuplicates(
    ) throws Exception {
        var productId = UUID.randomUUID();

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "productIds": ["%s", "%s"]
                                }
                                """.formatted(productId, productId)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(priceQuoteService);
    }

    @Test
    @DisplayName("Should return 400 when more than 100 product IDs are provided")
    void shouldReturnBadRequestWhenMoreThan100ProductIdsAreProvided(
    ) throws Exception {
        List<UUID> productIds = IntStream.range(0, 101)
                .mapToObj(i -> UUID.randomUUID())
                .toList();

        String request = objectMapper.writeValueAsString(
                new PriceQuoteRequest(productIds)
        );

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(priceQuoteService);
    }

    @Test
    @DisplayName("Should return 400 when productIds field is missing")
    void shouldReturnBadRequestWhenProductIdsAreMissing(
    ) throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(priceQuoteService);
    }
}