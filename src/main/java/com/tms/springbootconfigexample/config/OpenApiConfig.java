package com.tms.springbootconfigexample.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OPEN-API TOPIC.
 *
 * springdoc-openapi (see pom.xml) inspects your {@code @RestController}
 * classes and their request/response DTOs at RUNTIME (via reflection, on
 * startup + on demand) and generates an OpenAPI 3 document describing every
 * endpoint - no YAML/JSON spec to hand-write and keep in sync yourself.
 *
 * Once the app is running:
 *   - raw spec:  http://localhost:8080/v3/api-docs        (paths from application.yml)
 *   - human UI:  http://localhost:8080/swagger-ui.html
 *
 * This {@code @Bean} only customises the document's METADATA (title,
 * description, contact) - springdoc auto-discovers the actual endpoints from
 * web/ProductController.java without any further configuration. In a real
 * project you'd typically also add security scheme definitions here (e.g.
 * "this API requires a Bearer JWT") so Swagger UI can send authenticated
 * requests.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI springBootConfigExampleOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Spring Boot Config Example API")
                        .version("v1")
                        .description("Study project covering Spring Boot configuration, profiles, "
                                + "caching, MapStruct and OpenAPI.")
                        .contact(new Contact().name("Study Project")));
    }
}
