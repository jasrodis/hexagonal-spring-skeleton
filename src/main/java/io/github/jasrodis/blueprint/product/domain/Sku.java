package io.github.jasrodis.blueprint.product.domain;

import lombok.Value;
import lombok.experimental.Accessors;

import java.util.regex.Pattern;

/** Stock keeping unit: 3 to 20 upper-case letters, digits, or dashes, starting with a letter or digit. */
@Value
@Accessors(fluent = true)
public class Sku {

    private static final Pattern FORMAT = Pattern.compile("[A-Z0-9][A-Z0-9-]{2,19}");

    String value;

    public Sku(String value) {
        if (value == null || !FORMAT.matcher(value).matches()) {
            throw new InvalidProductException("SKU must have 3 to 20 upper-case letters, digits, or dashes");
        }
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}
