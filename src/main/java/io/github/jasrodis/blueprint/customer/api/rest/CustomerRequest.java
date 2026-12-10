package io.github.jasrodis.blueprint.customer.api.rest;

import lombok.Builder;

/** Request body of the customer API. Converted to the domain by {@link CustomerRestMapper}. */
@Builder
public record CustomerRequest(String firstName, String lastName) {
}
