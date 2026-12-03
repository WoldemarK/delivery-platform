package com.kroon.its.catalog.service.mapper;

import com.kroon.its.catalog.service.entity.Product;
import com.kroon.its.catalog.service.entity.ProductPriceHistory;
import com.kroon.its.common.dto.catalog.CreateProductRequest;
import com.kroon.its.common.dto.catalog.PriceQuoteItemResponse;
import com.kroon.its.common.dto.catalog.ProductPriceHistoryResponse;
import com.kroon.its.common.dto.catalog.ProductResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductResponse toResponse(Product product);

    @Mapping(target = "productId", source = "id")
    @Mapping(target = "productName", source = "name")
    @Mapping(target = "unitPrice", source = "price")
    PriceQuoteItemResponse toPriceQuoteItemResponse(Product product);

    ProductPriceHistoryResponse toProductPriceHistoryResponse(ProductPriceHistory history);


    default Product toProduct(CreateProductRequest request) {
        if (request == null) {
            return null;
        }
        return Product.builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .currency(request.currency())
                .build();
    }
}
