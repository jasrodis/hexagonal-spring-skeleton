package io.github.jasrodis.blueprint.customer.api.rest;

import io.github.jasrodis.blueprint.customer.application.RegisterCustomerCommand;
import io.github.jasrodis.blueprint.customer.application.RenameCustomerCommand;
import org.junit.jupiter.api.Test;

import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.TEST_CUSTOMER_ID;
import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.testCustomer;
import static org.assertj.core.api.Assertions.assertThat;

class CustomerRestMapperTest {

    @Test
    void should_convert_request_to_register_command() {
        assertThat(CustomerRestMapper.toRegisterCommand(TestCustomerRequest.TEST_CUSTOMER_REQUEST))
                .isEqualTo(new RegisterCustomerCommand("John", "Doe"));
    }

    @Test
    void should_convert_request_and_uuid_to_rename_command() {
        assertThat(CustomerRestMapper.toRenameCommand(TEST_CUSTOMER_ID.value(), TestCustomerRequest.TEST_CUSTOMER_REQUEST))
                .isEqualTo(new RenameCustomerCommand(TEST_CUSTOMER_ID, "John", "Doe"));
    }

    @Test
    void should_convert_uuid_to_domain_id() {
        assertThat(CustomerRestMapper.toId(TEST_CUSTOMER_ID.value())).isEqualTo(TEST_CUSTOMER_ID);
    }

    @Test
    void should_convert_domain_customer_to_response() {
        assertThat(CustomerRestMapper.toResponse(testCustomer()))
                .isEqualTo(TestCustomerResponse.TEST_CUSTOMER_RESPONSE);
    }
}
