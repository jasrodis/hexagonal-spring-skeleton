package io.github.jasrodis.blueprint.product.application.query;

import lombok.Builder;
import lombok.Value;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/** Read model of one product, shaped for display. It is not the aggregate and has no behavior. */
@Value
@Builder
@Accessors(fluent = true)
public class ProductView {
    String id;
    String sku;
    String name;
    BigDecimal price;
    String currency;
    String status;
}
