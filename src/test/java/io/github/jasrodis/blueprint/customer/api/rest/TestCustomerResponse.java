package io.github.jasrodis.blueprint.customer.api.rest;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.TEST_CUSTOMER_ID;
import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.TEST_CUSTOMER_NAME;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TestCustomerResponse {
    public static final CustomerResponse TEST_CUSTOMER_RESPONSE = CustomerResponse.builder()
            .id(TEST_CUSTOMER_ID.toString())
            .firstName(TEST_CUSTOMER_NAME.firstName())
            .lastName(TEST_CUSTOMER_NAME.lastName())
            .build();
}
