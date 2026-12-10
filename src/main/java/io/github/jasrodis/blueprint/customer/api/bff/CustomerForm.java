package io.github.jasrodis.blueprint.customer.api.bff;

import lombok.Builder;

/** The fields of the customer form. */
@Builder
public record CustomerForm(String firstName, String lastName) {
}
