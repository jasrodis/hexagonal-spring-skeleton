package io.github.jasrodis.blueprint.customer.config;

import io.github.jasrodis.blueprint.customer.config.cli.CustomerCliConfiguration;
import io.github.jasrodis.blueprint.customer.config.persistence.HibernatePersistenceConfiguration;
import io.github.jasrodis.blueprint.customer.config.persistence.JdbcPersistenceConfiguration;
import io.github.jasrodis.blueprint.customer.config.persistence.JooqPersistenceConfiguration;
import io.github.jasrodis.blueprint.customer.config.usecases.CustomerApplicationConfiguration;
import io.github.jasrodis.blueprint.customer.config.web.CustomerApiConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/** Wires the whole customer feature. Copy this class with the feature and list the feature's configurations here. */
@Configuration(proxyBeanMethods = false)
@Import({
        CustomerApplicationConfiguration.class,
        CustomerApiConfiguration.class,
        CustomerCliConfiguration.class,
        HibernatePersistenceConfiguration.class,
        JdbcPersistenceConfiguration.class,
        JooqPersistenceConfiguration.class
})
public class CustomerConfiguration {
}
