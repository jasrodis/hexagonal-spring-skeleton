package io.github.jasrodis.blueprint.customer.application;

import io.github.jasrodis.blueprint.customer.domain.CustomerId;

public record RenameCustomerCommand(CustomerId id, String firstName, String lastName) {
}
