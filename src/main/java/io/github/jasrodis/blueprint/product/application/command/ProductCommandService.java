package io.github.jasrodis.blueprint.product.application.command;

import io.github.jasrodis.blueprint.product.domain.Money;
import io.github.jasrodis.blueprint.product.domain.Product;
import io.github.jasrodis.blueprint.product.domain.ProductId;
import io.github.jasrodis.blueprint.product.domain.ProductIdGenerator;
import io.github.jasrodis.blueprint.product.domain.ProductName;
import io.github.jasrodis.blueprint.product.domain.ProductNotFoundException;
import io.github.jasrodis.blueprint.product.domain.ProductRepository;
import io.github.jasrodis.blueprint.product.domain.Sku;
import io.github.jasrodis.blueprint.product.domain.SkuUniqueness;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

/**
 * Command side: loads the aggregate, calls its behavior, and stores it. The business rules live in {@link Product}
 * and {@link SkuUniqueness}. Nothing here reads data for display: that is the job of the query side.
 */
@RequiredArgsConstructor
public class ProductCommandService implements ProductCommands {

    @NonNull
    private final ProductRepository repository;
    @NonNull
    private final ProductIdGenerator idGenerator;
    @NonNull
    private final SkuUniqueness skuUniqueness;

    @Override
    public ProductId register(RegisterProductCommand command) {
        Sku sku = new Sku(command.sku());
        skuUniqueness.ensureAvailable(sku);
        Product product = Product.register(idGenerator.next(), sku, new ProductName(command.name()),
                new Money(command.price(), command.currency()));
        repository.save(product);
        return product.id();
    }

    @Override
    public void changePrice(ChangeProductPriceCommand command) {
        Product product = load(command.id());
        product.changePrice(new Money(command.price(), command.currency()));
        repository.save(product);
    }

    @Override
    public void discontinue(ProductId id) {
        Product product = load(id);
        product.discontinue();
        repository.save(product);
    }

    private Product load(ProductId id) {
        return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }
}
