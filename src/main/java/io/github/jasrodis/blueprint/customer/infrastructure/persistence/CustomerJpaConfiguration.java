package io.github.jasrodis.blueprint.customer.infrastructure.persistence;

import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Profile("jpa")
@EntityScan(basePackageClasses = JpaCustomer.class)
@EnableJpaRepositories(basePackageClasses = JpaCustomerRepository.class)
@Configuration
public class CustomerJpaConfiguration {

    @Bean
    public CustomerRepository customerRepository(JpaCustomerRepository repository) {
        return new CustomerRepositoryJpaAdapter(repository);
    }
}
