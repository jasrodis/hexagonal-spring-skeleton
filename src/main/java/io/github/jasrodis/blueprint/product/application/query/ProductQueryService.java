package io.github.jasrodis.blueprint.product.application.query;

import io.github.jasrodis.blueprint.common.search.Page;
import io.github.jasrodis.blueprint.product.domain.ProductId;
import io.github.jasrodis.blueprint.product.domain.ProductNotFoundException;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

/** Query side: answers reads from the read model. It cannot change state. */
@RequiredArgsConstructor
public class ProductQueryService implements ProductQueries {

    @NonNull
    private final ProductReadModel readModel;

    @Override
    public ProductView get(ProductId id) {
        return readModel.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Override
    public Page<ProductView> search(ProductSearch search) {
        return readModel.search(search);
    }
}
