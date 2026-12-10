package io.github.jasrodis.blueprint.product.domain;

import lombok.Value;
import lombok.experimental.Accessors;

/** Display name of a {@link Product}: not blank, at most 100 characters. */
@Value
@Accessors(fluent = true)
public class ProductName {

    private static final int MAX_LENGTH = 100;

    String value;

    public ProductName(String value) {
        if (value == null || value.isBlank() || value.length() > MAX_LENGTH) {
            throw new InvalidProductException("name must not be blank and must have at most " + MAX_LENGTH + " characters");
        }
        this.value = value.strip();
    }

    @Override
    public String toString() {
        return value;
    }
}
