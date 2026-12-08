package io.github.jasrodis.blueprint.customer.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CustomerTest {

    @Test
    void should_register_a_customer_with_its_id_and_name() {
        Customer customer = Customer.register(TestCustomer.TEST_CUSTOMER_ID, TestCustomer.TEST_CUSTOMER_NAME);

        assertThat(customer.id()).isEqualTo(TestCustomer.TEST_CUSTOMER_ID);
        assertThat(customer.name()).isEqualTo(new CustomerName("John", "Doe"));
    }

    @Test
    void should_rename_a_customer_and_keep_its_identity() {
        Customer customer = TestCustomer.testCustomer();

        customer.rename(new CustomerName("Bob", "Dylan"));

        assertThat(customer.name()).isEqualTo(new CustomerName("Bob", "Dylan"));
        assertThat(customer.id()).isEqualTo(TestCustomer.TEST_CUSTOMER_ID);
    }

    @Test
    void should_be_equal_when_the_id_is_equal() {
        Customer renamed = TestCustomer.testCustomer();
        renamed.rename(new CustomerName("Bob", "Dylan"));

        assertThat(renamed).isEqualTo(TestCustomer.testCustomer());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void should_reject_a_blank_first_name(String firstName) {
        assertThatThrownBy(() -> new CustomerName(firstName, "Doe"))
                .isInstanceOf(InvalidCustomerNameException.class)
                .hasMessageContaining("first name");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void should_reject_a_blank_last_name(String lastName) {
        assertThatThrownBy(() -> new CustomerName("John", lastName))
                .isInstanceOf(InvalidCustomerNameException.class)
                .hasMessageContaining("last name");
    }

    @ParameterizedTest
    @CsvSource({"John,Doe,John,Doe,true", "John,Doe,Jane,Doe,false", "John,Doe,John,Smith,false"})
    void should_compare_names_by_value(String f1, String l1, String f2, String l2, boolean equal) {
        assertThat(new CustomerName(f1, l1).equals(new CustomerName(f2, l2))).isEqualTo(equal);
    }
}
