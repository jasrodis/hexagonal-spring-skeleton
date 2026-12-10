package io.github.jasrodis.blueprint.product.application.command;

import lombok.Value;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Value
@Accessors(fluent = true)
public class RegisterProductCommand {
    String sku;
    String name;
    BigDecimal price;
    String currency;
}
