package com.sherwinzeng.mementomed.identity.infrastructure.openapi;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI metadata for the Memento Med identity service.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Memento Med Identity API",
                version = "1.0.0",
                description = "APIs for authentication, user identity, token issuance, and permissions.",
                contact = @Contact(name = "mingmingzeng.com", url = "https://mingmingzeng.com"),
                license = @License(name = "Memento Med")
        ),
        servers = {
                @Server(url = "http://localhost:8200", description = "Local identity service")
        }
)
public class OpenApiConfiguration {
}
