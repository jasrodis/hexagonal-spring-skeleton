package io.github.jasrodis.blueprint.customer.config.usecases;

import io.github.jasrodis.blueprint.customer.application.CustomerService;
import io.github.jasrodis.blueprint.customer.application.CustomerUseCases;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import io.github.jasrodis.blueprint.customer.domain.CustomerIdGenerator;
import io.github.jasrodis.blueprint.customer.domain.CustomerNameUniqueness;
import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;
import io.github.jasrodis.blueprint.customer.infrastructure.ManagedCustomerUseCases;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

/** Wires the framework-free domain and application classes as Spring beans. */
@Configuration(proxyBeanMethods = false)
public class CustomerApplicationConfiguration {

    @Bean
    public CustomerUseCases customerUseCases(CustomerRepository repository, CustomerIdGenerator idGenerator) {
        CustomerService service = new CustomerService(repository, idGenerator, new CustomerNameUniqueness(repository));
        return new ManagedCustomerUseCases(service);
    }

    @Bean
    public CustomerIdGenerator customerIdGenerator() {
        return () -> new CustomerId(UUID.randomUUID());
    }
}
