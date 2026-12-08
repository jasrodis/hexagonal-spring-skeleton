package io.github.jasrodis.blueprint.customer.api;

import io.github.jasrodis.blueprint.customer.application.RegisterCustomerCommand;
import io.github.jasrodis.blueprint.customer.application.RenameCustomerCommand;
import org.junit.jupiter.api.Test;

import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.TEST_CUSTOMER_ID;
import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.testCustomer;
import static org.assertj.core.api.Assertions.assertThat;

class CustomerApiMapperTest {

    @Test
    void should_convert_request_to_register_command() {
        assertThat(CustomerApiMapper.toRegisterCommand(TestCustomerRequest.TEST_CUSTOMER_REQUEST))
                .isEqualTo(new RegisterCustomerCommand("John", "Doe"));
    }

    @Test
    void should_convert_request_and_uuid_to_rename_command() {
        assertThat(CustomerApiMapper.toRenameCommand(TEST_CUSTOMER_ID.value(), TestCustomerRequest.TEST_CUSTOMER_REQUEST))
                .isEqualTo(new RenameCustomerCommand(TEST_CUSTOMER_ID, "John", "Doe"));
    }

    @Test
    void should_convert_uuid_to_domain_id() {
        assertThat(CustomerApiMapper.toId(TEST_CUSTOMER_ID.value())).isEqualTo(TEST_CUSTOMER_ID);
    }

    @Test
    void should_convert_domain_customer_to_response() {
        assertThat(CustomerApiMapper.toResponse(testCustomer()))
                .isEqualTo(TestCustomerResponse.TEST_CUSTOMER_RESPONSE);
    }
}
