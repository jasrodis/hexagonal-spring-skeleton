package io.github.jasrodis.blueprint.product.infrastructure.persistence.hibernate;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaProductRepository extends JpaRepository<JpaProduct, UUID> {

    Optional<JpaProduct> findBySku(String sku);
}
