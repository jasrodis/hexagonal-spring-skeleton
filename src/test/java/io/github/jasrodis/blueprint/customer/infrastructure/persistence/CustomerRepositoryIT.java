package io.github.jasrodis.blueprint.customer.infrastructure.persistence;

import io.github.jasrodis.blueprint.customer.domain.Customer;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import io.github.jasrodis.blueprint.customer.domain.CustomerName;
import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;
import io.github.jasrodis.blueprint.support.PostgresTestConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"jpa", "test"})
@Import({CustomerJpaConfiguration.class, PostgresTestConfiguration.class})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DataJpaTest
public class CustomerRepositoryIT {

    @Autowired
    CustomerRepository repository;

    @Test
    @Transactional
    public void shouldSaveFindModifyAndDeleteACustomer() {
        CustomerId id = new CustomerId(UUID.randomUUID());
        Customer customer = Customer.register(id, new CustomerName("test", "test"));
        repository.save(customer);

        assertThat(repository.findById(id)).contains(customer);
        assertThat(repository.findById(id).orElseThrow().name()).isEqualTo(new CustomerName("test", "test"));
        assertThat(repository.findByName(new CustomerName("test", "test"))).contains(customer);

        customer.rename(new CustomerName("john", "doe"));
        repository.save(customer);

        assertThat(repository.findById(id).orElseThrow().name()).isEqualTo(new CustomerName("john", "doe"));
        assertThat(repository.findByName(new CustomerName("test", "test"))).isEmpty();

        repository.delete(id);
        assertThat(repository.findById(id)).isEmpty();
    }
}
