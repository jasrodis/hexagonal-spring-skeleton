package io.github.jasrodis.blueprint.product.domain;

public class SkuAlreadyUsedException extends RuntimeException {

    public SkuAlreadyUsedException(Sku sku) {
        super(String.format("a product with SKU %s already exists.", sku));
    }
}
