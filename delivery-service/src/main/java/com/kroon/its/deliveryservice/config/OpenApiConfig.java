package com.kroon.its.deliveryservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Delivery Service API",
                version = "1.0.0",
                description = "Delivery management API",
                contact = @Contact(
                        name = "Kovtunov Vladimir",
                        email = "kovtynov.vladimir@gmail.com",
                        url = "https://github.com/WoldemarK/delivery-platform"
                ),
                license = @License(
                        name = "Apache License 2.0",
                        url = "https://www.apache.org/licenses/LICENSE-2.0"
                )
        )
)
public class OpenApiConfig {
}
