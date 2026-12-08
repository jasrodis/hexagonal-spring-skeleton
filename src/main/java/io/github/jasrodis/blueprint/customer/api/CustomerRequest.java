package io.github.jasrodis.blueprint.customer.api;

import lombok.Builder;

/** Request body of the customer API. Converted to the domain by {@link CustomerApiMapper}. */
@Builder
public record CustomerRequest(String firstName, String lastName) {
}
