package com.kroon.its.order.service.config.client;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Configuration
@EnableConfigurationProperties(CatalogServiceProperties.class)
public class RestClientConfig {

    @Bean
    public RestClient.Builder restClientBuilder(
    ) {
        return RestClient.builder();
    }

    @Bean
    public RestClient restClient(RestClient.Builder builder, CatalogServiceProperties properties
    ) {
        var factory = new HttpComponentsClientHttpRequestFactory();

        factory.setConnectionRequestTimeout(
                Duration.ofMillis(properties.timeout().connectionRequest())
        );
        factory.setReadTimeout(Duration.ofMillis(properties.timeout().read()));

        return builder
                .baseUrl(properties.baseUrl())
                .requestFactory(factory)
                .defaultHeader(HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON_VALUE
                )
                .defaultHeader(HttpHeaders.ACCEPT,
                        MediaType.APPLICATION_JSON_VALUE
                )
                .defaultStatusHandler(HttpStatusCode::isError,
                        (request, response) -> {
                            String responseBody = new String(
                                    response.getBody().readAllBytes(),
                                    StandardCharsets.UTF_8
                            );
                            throw new CatalogServiceException(
                                    response.getStatusCode(),
                                    responseBody
                            );
                        }
                )
                .build();
    }
}