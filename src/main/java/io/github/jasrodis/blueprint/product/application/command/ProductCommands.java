package io.github.jasrodis.blueprint.product.application.command;

import io.github.jasrodis.blueprint.product.domain.ProductId;

/** Input port of the command side: every method changes state and returns no data, except the new id. */
public interface ProductCommands {

    ProductId register(RegisterProductCommand command);

    void changePrice(ChangeProductPriceCommand command);

    void discontinue(ProductId id);
}
