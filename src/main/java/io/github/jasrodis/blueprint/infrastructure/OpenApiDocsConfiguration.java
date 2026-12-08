package io.github.jasrodis.blueprint.infrastructure;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Publishes the contract file at {@code /openapi.yaml} and a Swagger UI at {@code /swagger-ui.html} that renders it.
 * The same file validates requests, so the documentation cannot drift from the behavior.
 */
@Configuration
public class OpenApiDocsConfiguration implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/swagger-ui.html", "/webjars/swagger-ui/index.html?url=/openapi.yaml");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/openapi.yaml").addResourceLocations("classpath:/api/");
    }
}
