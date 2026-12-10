package io.github.jasrodis.blueprint.product.domain;


import java.util.Optional;

/** Output port of the command side: loads and stores whole {@link Product} aggregates. */
public interface ProductRepository {

    Optional<Product> findById(ProductId id);

    Optional<Product> findBySku(Sku sku);

    /** Inserts the product, or updates it when a product with the same id exists. */
    void save(Product product);
}
