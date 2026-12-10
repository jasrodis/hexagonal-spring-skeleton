package io.github.jasrodis.blueprint.product.infrastructure.persistence.hibernate;

import io.github.jasrodis.blueprint.product.domain.Product;
import io.github.jasrodis.blueprint.product.domain.ProductId;
import io.github.jasrodis.blueprint.product.domain.ProductRepository;
import io.github.jasrodis.blueprint.product.domain.Sku;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/** Output adapter of the command side: stores product aggregates with Hibernate (JPA). */
@RequiredArgsConstructor
public class ProductRepositoryHibernateAdapter implements ProductRepository {

    @NonNull
    private final JpaProductRepository repository;

    @Override
    public Optional<Product> findById(ProductId id) {
        return repository.findById(id.value()).map(JpaProductMapper::toDomain);
    }

    @Override
    public Optional<Product> findBySku(Sku sku) {
        return repository.findBySku(sku.value()).map(JpaProductMapper::toDomain);
    }

    @Override
    public void save(Product product) {
        JpaProduct entity = repository.findById(product.id().value())
                .map(existing -> JpaProductMapper.copyInto(existing, product))
                .orElseGet(() -> JpaProductMapper.toEntity(product));
        repository.save(entity);
    }
}
