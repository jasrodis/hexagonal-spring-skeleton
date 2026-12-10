package io.github.jasrodis.blueprint.customer.config.web;

import io.github.jasrodis.blueprint.customer.api.bff.CustomerScreenController;
import io.github.jasrodis.blueprint.customer.api.rest.CustomerController;
import io.github.jasrodis.blueprint.customer.api.CustomerExceptionHandler;
import io.github.jasrodis.blueprint.customer.application.CustomerUseCases;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@ConditionalOnWebApplication
@Configuration(proxyBeanMethods = false)
public class CustomerApiConfiguration {

    @Bean
    public CustomerController customerController(CustomerUseCases useCases, MeterRegistry registry) {
        return new CustomerController(useCases, registry);
    }

    @Bean
    public CustomerScreenController customerScreenController(CustomerUseCases useCases) {
        return new CustomerScreenController(useCases);
    }

    @Bean
    public CustomerExceptionHandler customerExceptionHandler() {
        return new CustomerExceptionHandler();
    }
}
