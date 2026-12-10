package io.github.jasrodis.blueprint.product.application.command;

import io.github.jasrodis.blueprint.product.domain.ProductId;
import lombok.Value;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Value
@Accessors(fluent = true)
public class ChangeProductPriceCommand {
    ProductId id;
    BigDecimal price;
    String currency;
}
