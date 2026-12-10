package io.github.jasrodis.blueprint.customer.infrastructure.persistence.jooq;

import io.github.jasrodis.blueprint.customer.config.persistence.JooqPersistenceConfiguration;
import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;
import io.github.jasrodis.blueprint.customer.infrastructure.persistence.CustomerRepositoryContract;
import io.github.jasrodis.blueprint.support.PostgresTestConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jooq.test.autoconfigure.JooqTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@ActiveProfiles("test")
@TestPropertySource(properties = "app.persistence=jooq")
@Import({JooqPersistenceConfiguration.class, PostgresTestConfiguration.class})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@JooqTest
class CustomerRepositoryJooqIT extends CustomerRepositoryContract {

    @Autowired
    CustomerRepository repository;

    @Override
    protected CustomerRepository repository() {
        return repository;
    }
}
