package com.kroon.its.order.service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Value("${catalog-service.base-url}")
    private String url;

    @Value("${catalog-service.timeout.connect}")
    private int connectTimeout;

    @Value("${catalog-service.timeout.read}")
    private int readTimeout;

    @Bean
    public RestClient restClient(RestClient.Builder builder
    ) {

        var factory = new HttpComponentsClientHttpRequestFactory();

        factory.setConnectionRequestTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);

        return builder
                .baseUrl(url)
                .requestFactory(factory)
                .defaultHeader(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON_VALUE
                )
                .defaultHeader(
                        HttpHeaders.ACCEPT,
                        MediaType.APPLICATION_JSON_VALUE
                )
                .defaultStatusHandler(
                        HttpStatusCode::isError,
                        (request, response) -> {
                            throw new CatalogServiceException(
                                    "Catalog service returned: "
                                            + response.getStatusCode()
                            );
                        }
                )
                .build();
    }
}