package io.github.jasrodis.blueprint.customer.infrastructure.persistence;

import io.github.jasrodis.blueprint.common.search.FindCriteria;
import io.github.jasrodis.blueprint.common.search.InvalidFilterException;
import io.github.jasrodis.blueprint.customer.domain.Customer;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import io.github.jasrodis.blueprint.customer.domain.CustomerName;
import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Behavior every {@link CustomerRepository} adapter must have. Each persistence flavor runs this same suite, so
 * switching {@code app.persistence} never changes the behavior of the application.
 */
public abstract class CustomerRepositoryContract {

    protected abstract CustomerRepository repository();

    /** Starts every test from an empty store, whether or not the test runs in a rolled-back transaction. */
    @BeforeEach
    void emptyTheStore() {
        repository().findAll(FindCriteria.empty()).forEach(customer -> repository().delete(customer.id()));
    }

    private Customer saved(String firstName, String lastName) {
        Customer customer = Customer.register(new CustomerId(UUID.randomUUID()), new CustomerName(firstName, lastName));
        repository().save(customer);
        return customer;
    }

    @Test
    void should_save_find_modify_and_delete_a_customer() {
        Customer customer = saved("test", "test");

        assertThat(repository().findById(customer.id())).contains(customer);
        assertThat(repository().findById(customer.id()).orElseThrow().name()).isEqualTo(new CustomerName("test", "test"));
        assertThat(repository().findByName(new CustomerName("test", "test"))).contains(customer);

        customer.rename(new CustomerName("john", "doe"));
        repository().save(customer);

        assertThat(repository().findById(customer.id()).orElseThrow().name()).isEqualTo(new CustomerName("john", "doe"));
        assertThat(repository().findByName(new CustomerName("test", "test"))).isEmpty();
        assertThat(repository().findAll(FindCriteria.empty())).containsExactly(customer);

        repository().delete(customer.id());
        assertThat(repository().findById(customer.id())).isEmpty();
    }

    @Test
    void should_not_fail_when_deleting_an_unknown_customer() {
        repository().delete(new CustomerId(UUID.randomUUID()));
    }

    @ParameterizedTest
    @CsvSource({
            "firstName:Jo, 2",
            "firstName:John, 1",
            "lastName:Do, 3",
            "firstName>K, 1",
            "firstName<Jo, 1",
            "lastName:_oe, 0"
    })
    void should_filter_customers_with_the_same_semantics(String filter, int expected) {
        saved("John", "Doe");
        saved("Joan", "Doe");
        saved("Alice", "Smith");
        saved("Kate", "Doe-Roe");

        assertThat(repository().findAll(FindCriteria.from(filter))).hasSize(expected);
    }

    @Test
    void should_treat_like_wildcards_in_a_filter_value_as_plain_text() {
        saved("John", "Doe");

        assertThat(repository().findAll(List.of(FindCriteria.of("firstName", ":", "%")))).isEmpty();
        assertThat(repository().findAll(List.of(FindCriteria.of("firstName", ":", "J_hn")))).isEmpty();
    }

    @Test
    void should_reject_an_unsupported_filter_operation() {
        List<FindCriteria> criteria = List.of(FindCriteria.of("firstName", "~", "abc"));

        assertThatThrownBy(() -> repository().findAll(criteria)).isInstanceOf(InvalidFilterException.class);
    }

    @Test
    void should_combine_filters_with_and() {
        saved("John", "Doe");
        saved("Joan", "Smith");

        assertThat(repository().findAll(FindCriteria.from("firstName:Jo,lastName:Doe"))).hasSize(1);
    }

    @ParameterizedTest
    @CsvSource({"id:abc", "pk:abc", "password:abc"})
    void should_reject_a_filter_on_a_field_or_operation_that_is_not_allowed(String filter) {
        assertThatThrownBy(() -> repository().findAll(FindCriteria.from(filter)))
                .isInstanceOf(InvalidFilterException.class);
    }
}
