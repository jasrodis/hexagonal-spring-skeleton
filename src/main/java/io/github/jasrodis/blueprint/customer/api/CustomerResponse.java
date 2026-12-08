package io.github.jasrodis.blueprint.customer.api;

import lombok.Builder;

/** Response body of the customer API. Built from the domain by {@link CustomerApiMapper}. */
@Builder
public record CustomerResponse(String id, String fullName, String firstName, String lastName) {

    public CustomerResponse {
        if (fullName == null) {
            fullName = String.format("%s %s", firstName, lastName);
        }
    }
}
