package com.kroon.its.order.service.config.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "catalog-service")
public record CatalogServiceProperties
        (
                String baseUrl,
                Timeout timeout
        ) {

    public record Timeout(
            int connect,
            int connectionRequest,
            int read
    ) {
    }
}
