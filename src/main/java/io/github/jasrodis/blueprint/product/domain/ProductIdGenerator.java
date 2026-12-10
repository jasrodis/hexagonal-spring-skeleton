package io.github.jasrodis.blueprint.product.domain;


/** Output port: provides identities for new products. */
@FunctionalInterface
public interface ProductIdGenerator {

    ProductId next();
}
