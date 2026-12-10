package io.github.jasrodis.blueprint.customer.config.persistence;

import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;
import io.github.jasrodis.blueprint.customer.infrastructure.persistence.hibernate.CustomerRepositoryHibernateAdapter;
import io.github.jasrodis.blueprint.customer.infrastructure.persistence.hibernate.JpaCustomer;
import io.github.jasrodis.blueprint.customer.infrastructure.persistence.hibernate.JpaCustomerRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** Stores customers with Hibernate (JPA) and Spring Data. This is the default: {@code app.persistence=hibernate}. */
@ConditionalOnProperty(prefix = "app", name = "persistence", havingValue = "hibernate", matchIfMissing = true)
@EntityScan(basePackageClasses = JpaCustomer.class)
@EnableJpaRepositories(basePackageClasses = JpaCustomerRepository.class)
@Configuration(proxyBeanMethods = false)
public class HibernatePersistenceConfiguration {

    @Bean
    public CustomerRepository customerRepository(JpaCustomerRepository repository) {
        return new CustomerRepositoryHibernateAdapter(repository);
    }
}
