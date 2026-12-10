package io.github.jasrodis.blueprint.customer.infrastructure.persistence.hibernate;

import io.github.jasrodis.blueprint.customer.config.persistence.HibernatePersistenceConfiguration;
import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;
import io.github.jasrodis.blueprint.customer.infrastructure.persistence.CustomerRepositoryContract;
import io.github.jasrodis.blueprint.support.PostgresTestConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@Import({HibernatePersistenceConfiguration.class, PostgresTestConfiguration.class})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DataJpaTest
class CustomerRepositoryHibernateIT extends CustomerRepositoryContract {

    @Autowired
    CustomerRepository repository;

    @Override
    protected CustomerRepository repository() {
        return repository;
    }
}
