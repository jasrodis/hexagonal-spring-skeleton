package io.github.jasrodis.blueprint.customer.domain;

/** The full name of a {@link Customer}. Immutable and always valid. */
public record CustomerName(String firstName, String lastName) {

    public CustomerName {
        requireText(firstName, "first name");
        requireText(lastName, "last name");
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidCustomerNameException(field + " must not be blank");
        }
    }
}
