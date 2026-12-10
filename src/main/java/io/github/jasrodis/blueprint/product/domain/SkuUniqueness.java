package io.github.jasrodis.blueprint.product.domain;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

/** Domain service: two products cannot share a SKU. */
@RequiredArgsConstructor
public class SkuUniqueness {

    @NonNull
    private final ProductRepository repository;

    /** @throws SkuAlreadyUsedException when a product already has the SKU */
    public void ensureAvailable(Sku sku) {
        if (repository.findBySku(sku).isPresent()) {
            throw new SkuAlreadyUsedException(sku);
        }
    }
}
