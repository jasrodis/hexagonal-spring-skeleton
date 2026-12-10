package io.github.jasrodis.blueprint.product.domain;

import lombok.NonNull;
import lombok.Value;
import lombok.experimental.Accessors;

import java.util.UUID;

/** Identity of a {@link Product}. */
@Value
@Accessors(fluent = true)
public class ProductId {

    @NonNull
    UUID value;

    public static ProductId parse(String id) {
        return new ProductId(UUID.fromString(id));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
