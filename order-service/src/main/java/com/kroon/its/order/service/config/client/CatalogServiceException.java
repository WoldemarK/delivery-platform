package com.kroon.its.order.service.config.client;

import lombok.Getter;
import org.springframework.http.HttpStatusCode;

@Getter
public class CatalogServiceException extends RuntimeException {

    private final HttpStatusCode statusCode;
    private final String responseBody;

    public CatalogServiceException(HttpStatusCode statusCode, String responseBody
    ) {
        super("Catalog service returned HTTP " + statusCode.value());
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

}
