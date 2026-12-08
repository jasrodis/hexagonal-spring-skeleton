package io.github.jasrodis.blueprint.customer.cdc.spring.provider;

import io.github.jasrodis.blueprint.infrastructure.WebSecurityConfiguration;
import io.github.jasrodis.blueprint.infrastructure.WebValidationConfiguration;
import io.github.jasrodis.blueprint.customer.infrastructure.CustomerApplicationConfiguration;
import io.github.jasrodis.blueprint.customer.api.CustomerController;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;

@EnableAutoConfiguration(excludeName = {
        "org.springframework.boot.liquibase.autoconfigure.LiquibaseAutoConfiguration",
        "org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration",
        "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration",
        "org.springframework.boot.micrometer.metrics.autoconfigure.MetricsAutoConfiguration"
})
@Import({
        CustomerController.class,
        WebSecurityConfiguration.class,
        WebValidationConfiguration.class,
        CustomerApplicationConfiguration.class
})
@TestConfiguration
public class CustomerVerifierContextConfiguration {
}
