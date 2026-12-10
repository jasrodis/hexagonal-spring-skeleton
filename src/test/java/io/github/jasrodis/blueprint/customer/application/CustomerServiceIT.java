package io.github.jasrodis.blueprint.customer.application;

import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import io.github.jasrodis.blueprint.customer.domain.CustomerName;
import io.github.jasrodis.blueprint.customer.domain.CustomerNotFoundException;
import io.github.jasrodis.blueprint.customer.config.usecases.CustomerApplicationConfiguration;
import io.github.jasrodis.blueprint.customer.config.persistence.HibernatePersistenceConfiguration;
import io.github.jasrodis.blueprint.support.PostgresTestConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ActiveProfiles("test")
@Import({HibernatePersistenceConfiguration.class, CustomerApplicationConfiguration.class, PostgresTestConfiguration.class})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DataJpaTest
public class CustomerServiceIT {

    @Autowired
    CustomerUseCases useCases;

    @Test
    @Transactional
    public void shouldRegisterFindRenameAndRemoveACustomer() {
        CustomerId id = useCases.register(new RegisterCustomerCommand("John", "Doe"));

        assertThat(useCases.get(id).name()).isEqualTo(new CustomerName("John", "Doe"));

        useCases.rename(new RenameCustomerCommand(id, "Bob", "Dylan"));
        assertThat(useCases.get(id).name()).isEqualTo(new CustomerName("Bob", "Dylan"));

        useCases.remove(id);
        assertThatThrownBy(() -> useCases.get(id)).isInstanceOf(CustomerNotFoundException.class);
    }
}
