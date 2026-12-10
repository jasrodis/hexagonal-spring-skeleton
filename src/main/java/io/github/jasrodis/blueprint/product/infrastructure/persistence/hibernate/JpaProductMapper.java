package io.github.jasrodis.blueprint.product.infrastructure.persistence.hibernate;

import io.github.jasrodis.blueprint.product.domain.Money;
import io.github.jasrodis.blueprint.product.domain.Product;
import io.github.jasrodis.blueprint.product.domain.ProductId;
import io.github.jasrodis.blueprint.product.domain.ProductName;
import io.github.jasrodis.blueprint.product.domain.ProductStatus;
import io.github.jasrodis.blueprint.product.domain.Sku;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Converts between the JPA representation and the domain. The domain never sees JPA types. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class JpaProductMapper {

    static JpaProduct toEntity(Product product) {
        return copyInto(new JpaProduct(), product);
    }

    static JpaProduct copyInto(JpaProduct entity, Product product) {
        entity.setId(product.id().value());
        entity.setSku(product.sku().value());
        entity.setName(product.name().value());
        entity.setPriceAmount(product.price().amount());
        entity.setPriceCurrency(product.price().currency());
        entity.setStatus(product.status().name());
        return entity;
    }

    static Product toDomain(JpaProduct entity) {
        return Product.restore(
                new ProductId(entity.getId()),
                new Sku(entity.getSku()),
                new ProductName(entity.getName()),
                new Money(entity.getPriceAmount(), entity.getPriceCurrency()),
                ProductStatus.valueOf(entity.getStatus()));
    }
}
