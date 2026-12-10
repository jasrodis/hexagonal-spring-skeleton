package io.github.jasrodis.blueprint.product.application.query;

import io.github.jasrodis.blueprint.common.search.Page;
import io.github.jasrodis.blueprint.product.domain.ProductId;

/** Input port of the query side: every method only reads. */
public interface ProductQueries {

    ProductView get(ProductId id);

    Page<ProductView> search(ProductSearch search);
}
