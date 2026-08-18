package com.sherwinzeng.mementomed.education.infrastructure.openapi;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI metadata for the Memento Med medical education service.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Memento Med Medical Education API",
                version = "1.0.0",
                description = "APIs for medical vocabulary learning, practice submission, and memory scheduling.",
                contact = @Contact(name = "mingmingzeng.com", url = "https://mingmingzeng.com"),
                license = @License(name = "Memento Med")
        ),
        servers = {
                @Server(url = "http://localhost:8201", description = "Local medical education service")
        }
)
public class OpenApiConfiguration {
}
