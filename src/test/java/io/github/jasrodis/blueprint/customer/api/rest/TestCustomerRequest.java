package io.github.jasrodis.blueprint.customer.api.rest;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.TEST_CUSTOMER_NAME;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TestCustomerRequest {
    public static final CustomerRequest TEST_CUSTOMER_REQUEST = CustomerRequest.builder()
            .firstName(TEST_CUSTOMER_NAME.firstName())
            .lastName(TEST_CUSTOMER_NAME.lastName())
            .build();
}
