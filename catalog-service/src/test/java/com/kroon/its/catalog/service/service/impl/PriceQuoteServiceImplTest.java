package com.kroon.its.catalog.service.service.impl;

import com.kroon.its.catalog.service.entity.Product;
import com.kroon.its.catalog.service.exception.ProductNotActiveException;
import com.kroon.its.catalog.service.exception.ProductNotFoundException;
import com.kroon.its.catalog.service.mapper.ProductMapper;
import com.kroon.its.catalog.service.repository.ProductRepository;
import com.kroon.its.common.dto.catalog.PriceQuoteItemResponse;
import com.kroon.its.common.dto.catalog.PriceQuoteRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PriceQuoteServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Spy
    private ProductMapper productMapper = Mappers.getMapper(ProductMapper.class);

    @InjectMocks
    private PriceQuoteServiceImpl priceQuoteService;

    @Test
    @DisplayName("Should return price quote for single active product")
    void shouldReturnPriceQuoteForSingleProduct(
    ) {
        var productId = UUID.randomUUID();

        var product = createProduct(productId, true);

        when(productRepository.findAllById(List.of(productId))).thenReturn(List.of(product));

        var expectedItem = productMapper.toPriceQuoteItemResponse(product);

        var response = priceQuoteService.getPriceQuote(new PriceQuoteRequest(List.of(productId)));

        assertThat(response.items()).hasSize(1).containsExactly(expectedItem);

        verify(productRepository).findAllById(List.of(productId));
    }

    @Test
    @DisplayName("Should return price quotes for multiple active products")
    void shouldReturnPriceQuotesForMultipleProducts(
    ) {
        var firstId = UUID.randomUUID();
        var secondId = UUID.randomUUID();

        var firstProduct = createProduct(firstId, true);
        var secondProduct = createProduct(secondId, true);

        when(productRepository.findAllById(List.of(firstId, secondId))).thenReturn(List.of(firstProduct, secondProduct));

        var response = priceQuoteService.getPriceQuote(new PriceQuoteRequest(List.of(firstId, secondId)));

        assertThat(response.items()).hasSize(2)
                .containsExactly(
                        productMapper.toPriceQuoteItemResponse(firstProduct),
                        productMapper.toPriceQuoteItemResponse(secondProduct)
                );

        verify(productRepository, times(1)).findAllById(List.of(firstId, secondId));
    }

    @Test
    @DisplayName("Should preserve request product order")
    void shouldPreserveRequestProductOrder(
    ) {
        var firstId = UUID.randomUUID();
        var secondId = UUID.randomUUID();

        var firstProduct = createProduct(firstId, true);
        var secondProduct = createProduct(secondId, true);

        when(productRepository.findAllById(List.of(firstId, secondId))).thenReturn(List.of(secondProduct, firstProduct));

        var response = priceQuoteService.getPriceQuote(new PriceQuoteRequest(List.of(firstId, secondId)));

        assertThat(response.items())
                .extracting(PriceQuoteItemResponse::productId)
                .containsExactly(firstId, secondId);
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when product does not exist")
    void shouldThrowExceptionWhenProductNotFound(
    ) {
        var productId = UUID.randomUUID();

        when(productRepository.findAllById(List.of(productId))).thenReturn(List.of());

        assertThatThrownBy(() -> priceQuoteService.getPriceQuote(new PriceQuoteRequest(List.of(productId))))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    @DisplayName("Should throw ProductNotActiveException when product is inactive")
    void shouldThrowExceptionWhenProductIsInactive(
    ) {
        var productId = UUID.randomUUID();

        var product = createProduct(productId, false);

        when(productRepository.findAllById(List.of(productId))).thenReturn(List.of(product));

        assertThatThrownBy(() -> priceQuoteService.getPriceQuote(new PriceQuoteRequest(List.of(productId))))
                .isInstanceOf(ProductNotActiveException.class);
    }

    @Test
    @DisplayName("Should throw ProductNotActiveException when active is null")
    void shouldThrowExceptionWhenActiveIsNull(
    ) {
        var productId = UUID.randomUUID();

        var product = createProduct(productId, null);

        when(productRepository.findAllById(List.of(productId))).thenReturn(List.of(product));

        assertThatThrownBy(() -> priceQuoteService.getPriceQuote(new PriceQuoteRequest(List.of(productId))))
                .isInstanceOf(ProductNotActiveException.class);
    }

    @Test
    @DisplayName("Should throw NullPointerException when request is null")
    void shouldThrowExceptionWhenRequestIsNull(
    ) {
        assertThatNullPointerException()
                .isThrownBy(() -> priceQuoteService.getPriceQuote(null))
                .withMessage("PriceQuoteRequest must not be null");

        verifyNoInteractions(productRepository);
    }

    @Test
    @DisplayName("Should prioritize missing product over inactive product")
    void shouldPrioritizeMissingProductOverInactiveProduct() {
        var inactiveProductId = UUID.randomUUID();
        var missingProductId = UUID.randomUUID();

        var inactiveProduct = createProduct(inactiveProductId, false);

        when(productRepository.findAllById(List.of(inactiveProductId, missingProductId)))
                .thenReturn(List.of(inactiveProduct));

        assertThatThrownBy(() -> priceQuoteService.getPriceQuote(
                new PriceQuoteRequest(List.of(inactiveProductId, missingProductId))))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining(missingProductId.toString());

        verify(productRepository).findAllById(List.of(inactiveProductId, missingProductId));
    }

    private Product createProduct(UUID id, Boolean active) {
        return Product.builder()
                .id(id)
                .active(active)
                .build();
    }
}