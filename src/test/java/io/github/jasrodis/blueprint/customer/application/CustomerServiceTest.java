package io.github.jasrodis.blueprint.customer.application;

import io.github.jasrodis.blueprint.common.util.search.FindCriteria;
import io.github.jasrodis.blueprint.customer.domain.CustomerAlreadyExistException;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import io.github.jasrodis.blueprint.customer.domain.CustomerName;
import io.github.jasrodis.blueprint.customer.domain.CustomerNameUniqueness;
import io.github.jasrodis.blueprint.customer.domain.CustomerNotFoundException;
import io.github.jasrodis.blueprint.customer.domain.InvalidCustomerNameException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.TEST_CUSTOMER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Use-case tests with no Spring and no database: the application layer is plain Java. */
class CustomerServiceTest {

    InMemoryCustomerRepository repository = new InMemoryCustomerRepository();
    CustomerUseCases useCases;

    @BeforeEach
    void setUp() {
        useCases = new CustomerService(repository, () -> TEST_CUSTOMER_ID, new CustomerNameUniqueness(repository));
    }

    @Test
    void should_register_and_get_a_customer() {
        CustomerId id = useCases.register(new RegisterCustomerCommand("John", "Doe"));

        assertThat(id).isEqualTo(TEST_CUSTOMER_ID);
        assertThat(useCases.get(id).name()).isEqualTo(new CustomerName("John", "Doe"));
        assertThat(useCases.list(FindCriteria.empty())).hasSize(1);
    }

    @Test
    void should_not_register_two_customers_with_the_same_name() {
        useCases.register(new RegisterCustomerCommand("John", "Doe"));

        assertThatThrownBy(() -> useCases.register(new RegisterCustomerCommand("John", "Doe")))
                .isInstanceOf(CustomerAlreadyExistException.class);
    }

    @ParameterizedTest
    @CsvSource({"'',Doe", "John,''", "' ',' '"})
    void should_not_register_a_customer_with_a_blank_name(String firstName, String lastName) {
        assertThatThrownBy(() -> useCases.register(new RegisterCustomerCommand(firstName, lastName)))
                .isInstanceOf(InvalidCustomerNameException.class);
        assertThat(repository.store).isEmpty();
    }

    @Test
    void should_rename_a_customer() {
        CustomerId id = useCases.register(new RegisterCustomerCommand("John", "Doe"));

        useCases.rename(new RenameCustomerCommand(id, "Bob", "Dylan"));

        assertThat(useCases.get(id).name()).isEqualTo(new CustomerName("Bob", "Dylan"));
    }

    @Test
    void should_allow_a_customer_to_keep_its_own_name() {
        CustomerId id = useCases.register(new RegisterCustomerCommand("John", "Doe"));

        useCases.rename(new RenameCustomerCommand(id, "John", "Doe"));

        assertThat(useCases.get(id).name()).isEqualTo(new CustomerName("John", "Doe"));
    }

    @Test
    void should_not_rename_a_customer_to_the_name_of_another() {
        repository.save(io.github.jasrodis.blueprint.customer.domain.Customer.restore(
                new CustomerId(java.util.UUID.randomUUID()), new CustomerName("Bob", "Dylan")));
        CustomerId id = useCases.register(new RegisterCustomerCommand("John", "Doe"));

        assertThatThrownBy(() -> useCases.rename(new RenameCustomerCommand(id, "Bob", "Dylan")))
                .isInstanceOf(CustomerAlreadyExistException.class);
        assertThat(useCases.get(id).name()).isEqualTo(new CustomerName("John", "Doe"));
    }

    @Test
    void should_fail_to_rename_or_remove_an_unknown_customer() {
        assertThatThrownBy(() -> useCases.rename(new RenameCustomerCommand(TEST_CUSTOMER_ID, "Bob", "Dylan")))
                .isInstanceOf(CustomerNotFoundException.class);
        assertThatThrownBy(() -> useCases.remove(TEST_CUSTOMER_ID)).isInstanceOf(CustomerNotFoundException.class);
    }

    @Test
    void should_remove_a_customer() {
        CustomerId id = useCases.register(new RegisterCustomerCommand("John", "Doe"));

        useCases.remove(id);

        assertThatThrownBy(() -> useCases.get(id)).isInstanceOf(CustomerNotFoundException.class);
    }
}
