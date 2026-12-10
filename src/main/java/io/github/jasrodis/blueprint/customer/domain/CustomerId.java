package io.github.jasrodis.blueprint.customer.domain;

import lombok.NonNull;
import lombok.Value;
import lombok.experimental.Accessors;

import java.util.UUID;

/** Identity of a {@link Customer}. */
@Value
@Accessors(fluent = true)
public class CustomerId {

    @NonNull
    UUID value;

    public static CustomerId parse(String id) {
        return new CustomerId(UUID.fromString(id));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
