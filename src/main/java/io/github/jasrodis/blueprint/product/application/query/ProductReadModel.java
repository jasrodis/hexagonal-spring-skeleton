package io.github.jasrodis.blueprint.product.application.query;

import io.github.jasrodis.blueprint.common.search.Page;
import io.github.jasrodis.blueprint.product.domain.ProductId;

import java.util.Optional;

/**
 * Output port of the query side. It returns read models directly and never loads the aggregate, so reads can use
 * the query technology that suits them.
 */
public interface ProductReadModel {

    Optional<ProductView> findById(ProductId id);

    Page<ProductView> search(ProductSearch search);
}
