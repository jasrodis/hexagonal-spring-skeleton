package io.github.jasrodis.blueprint.customer.infrastructure;

import io.github.jasrodis.blueprint.customer.application.CustomerService;
import io.github.jasrodis.blueprint.customer.application.CustomerUseCases;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import io.github.jasrodis.blueprint.customer.domain.CustomerIdGenerator;
import io.github.jasrodis.blueprint.customer.domain.CustomerNameUniqueness;
import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.util.UUID;

/** Wires the framework-free domain and application classes as Spring beans. */
@EnableTransactionManagement
@Configuration
public class CustomerApplicationConfiguration {

    @Bean
    public CustomerUseCases customerUseCases(CustomerRepository repository, CustomerIdGenerator idGenerator) {
        CustomerService service = new CustomerService(repository, idGenerator, new CustomerNameUniqueness(repository));
        return new GuardedCustomerUseCases(service);
    }

    @Bean
    public CustomerIdGenerator customerIdGenerator() {
        return () -> new CustomerId(UUID.randomUUID());
    }
}
