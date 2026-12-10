package io.github.jasrodis.blueprint.product.domain;


public class ProductDiscontinuedException extends RuntimeException {

    public ProductDiscontinuedException(ProductId id) {
        super(String.format("product %s is discontinued.", id));
    }
}
