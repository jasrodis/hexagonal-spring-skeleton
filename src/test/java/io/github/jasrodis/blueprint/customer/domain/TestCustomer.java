package io.github.jasrodis.blueprint.customer.domain;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TestCustomer {
    public static final CustomerId TEST_CUSTOMER_ID = CustomerId.parse("64a0f7d1-7b25-412d-b1e0-abacde3c21cd");

    public static final CustomerName TEST_CUSTOMER_NAME = new CustomerName("John", "Doe");

    public static Customer testCustomer() {
        return Customer.restore(TEST_CUSTOMER_ID, TEST_CUSTOMER_NAME);
    }
}
