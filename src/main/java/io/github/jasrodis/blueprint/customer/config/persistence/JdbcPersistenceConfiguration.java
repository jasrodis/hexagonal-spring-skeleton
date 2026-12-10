package io.github.jasrodis.blueprint.customer.config.persistence;

import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;
import io.github.jasrodis.blueprint.customer.infrastructure.persistence.jdbc.CustomerRepositoryJdbcAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

/** Stores customers with plain SQL queries: {@code app.persistence=jdbc}. */
@ConditionalOnProperty(prefix = "app", name = "persistence", havingValue = "jdbc")
@Configuration(proxyBeanMethods = false)
public class JdbcPersistenceConfiguration {

    @Bean
    public CustomerRepository customerRepository(JdbcClient jdbc) {
        return new CustomerRepositoryJdbcAdapter(jdbc);
    }
}
