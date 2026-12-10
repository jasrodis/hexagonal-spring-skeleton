package io.github.jasrodis.blueprint.product.application;

import io.github.jasrodis.blueprint.product.domain.Product;
import io.github.jasrodis.blueprint.product.domain.ProductId;
import io.github.jasrodis.blueprint.product.domain.ProductRepository;
import io.github.jasrodis.blueprint.product.domain.Sku;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Test double of the command-side port. */
public class InMemoryProductRepository implements ProductRepository {

    public final Map<ProductId, Product> store = new LinkedHashMap<>();

    @Override
    public Optional<Product> findById(ProductId id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<Product> findBySku(Sku sku) {
        return store.values().stream().filter(product -> product.sku().equals(sku)).findFirst();
    }

    @Override
    public void save(Product product) {
        store.put(product.id(), product);
    }
}
