package io.github.jasrodis.blueprint.customer.api.bff;

import io.github.jasrodis.blueprint.customer.domain.Customer;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import io.github.jasrodis.blueprint.customer.domain.CustomerName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.TEST_CUSTOMER_ID;
import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.testCustomer;
import static org.assertj.core.api.Assertions.assertThat;

class CustomerScreenMapperTest {

    @Test
    void should_shape_the_detail_screen_for_display() {
        CustomerDetailScreen screen = CustomerScreenMapper.toDetailScreen(testCustomer(), true, false);

        assertThat(screen).isEqualTo(new CustomerDetailScreen(
                TEST_CUSTOMER_ID.toString(), "Doe, John", "JD", "John", "Doe", true, false));
    }

    @Test
    void should_sort_the_list_screen_by_last_then_first_name_and_link_to_details() {
        Customer smith = Customer.restore(new CustomerId(UUID.randomUUID()), new CustomerName("alice", "Smith"));
        Customer doe = testCustomer();
        Customer doeJane = Customer.restore(new CustomerId(UUID.randomUUID()), new CustomerName("Jane", "Doe"));

        CustomerListScreen screen = CustomerScreenMapper.toListScreen(List.of(smith, doe, doeJane));

        assertThat(screen.title()).isEqualTo("Customers (3)");
        assertThat(screen.items()).extracting(CustomerListItem::displayName)
                .containsExactly("Doe, Jane", "Doe, John", "Smith, alice");
        assertThat(screen.items()).extracting(CustomerListItem::initials).containsExactly("JD", "JD", "AS");
        assertThat(screen.items().get(1).detailsPath()).isEqualTo("/bff/customers/" + TEST_CUSTOMER_ID);
    }
}
