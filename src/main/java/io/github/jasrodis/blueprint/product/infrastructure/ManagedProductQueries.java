package io.github.jasrodis.blueprint.product.infrastructure;

import io.github.jasrodis.blueprint.common.search.Page;
import io.github.jasrodis.blueprint.product.application.query.ProductQueries;
import io.github.jasrodis.blueprint.product.application.query.ProductSearch;
import io.github.jasrodis.blueprint.product.application.query.ProductView;
import io.github.jasrodis.blueprint.product.domain.ProductId;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;

/** Adds a read-only transaction and the USER role check around the framework-free query side. */
@PreAuthorize("hasAnyRole('USER','ADMIN')")
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ManagedProductQueries implements ProductQueries {

    @NonNull
    private final ProductQueries delegate;

    @Override
    public ProductView get(ProductId id) {
        return delegate.get(id);
    }

    @Override
    public Page<ProductView> search(ProductSearch search) {
        return delegate.search(search);
    }
}
