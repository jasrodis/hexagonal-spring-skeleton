package io.github.jasrodis.blueprint.customer.config.persistence;

import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;
import io.github.jasrodis.blueprint.customer.infrastructure.persistence.jooq.CustomerRepositoryJooqAdapter;
import org.jooq.DSLContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Stores customers with jOOQ: {@code app.persistence=jooq}. */
@ConditionalOnProperty(prefix = "app", name = "persistence", havingValue = "jooq")
@Configuration(proxyBeanMethods = false)
public class JooqPersistenceConfiguration {

    @Bean
    public CustomerRepository customerRepository(DSLContext dsl) {
        return new CustomerRepositoryJooqAdapter(dsl);
    }
}
