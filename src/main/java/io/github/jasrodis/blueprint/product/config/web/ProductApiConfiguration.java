package io.github.jasrodis.blueprint.product.config.web;

import io.github.jasrodis.blueprint.product.api.ProductExceptionHandler;
import io.github.jasrodis.blueprint.product.api.rest.ProductCommandController;
import io.github.jasrodis.blueprint.product.api.rest.ProductQueryController;
import io.github.jasrodis.blueprint.product.application.command.ProductCommands;
import io.github.jasrodis.blueprint.product.application.query.ProductQueries;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@ConditionalOnWebApplication
@Configuration(proxyBeanMethods = false)
public class ProductApiConfiguration {

    @Bean
    public ProductCommandController productCommandController(ProductCommands commands) {
        return new ProductCommandController(commands);
    }

    @Bean
    public ProductQueryController productQueryController(ProductQueries queries) {
        return new ProductQueryController(queries);
    }

    @Bean
    public ProductExceptionHandler productExceptionHandler() {
        return new ProductExceptionHandler();
    }
}
