package io.github.jasrodis.blueprint.product.domain;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(ProductId id) {
        super(String.format("product %s does not exist.", id));
    }
}
