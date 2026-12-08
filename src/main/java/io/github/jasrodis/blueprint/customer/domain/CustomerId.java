package io.github.jasrodis.blueprint.customer.domain;

import java.util.Objects;
import java.util.UUID;

/** Identity of a {@link Customer}. */
public record CustomerId(UUID value) {

    public CustomerId {
        Objects.requireNonNull(value, "customer id is required");
    }

    public static CustomerId parse(String id) {
        return new CustomerId(UUID.fromString(id));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
