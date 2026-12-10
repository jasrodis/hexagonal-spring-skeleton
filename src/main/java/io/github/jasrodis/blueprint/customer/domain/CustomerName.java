package io.github.jasrodis.blueprint.customer.domain;

import lombok.Value;
import lombok.experimental.Accessors;

/** The full name of a {@link Customer}. Immutable and always valid. */
@Value
@Accessors(fluent = true)
public class CustomerName {

    String firstName;
    String lastName;

    public CustomerName(String firstName, String lastName) {
        this.firstName = requireText(firstName, "first name");
        this.lastName = requireText(lastName, "last name");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidCustomerNameException(field + " must not be blank");
        }
        return value;
    }
}
