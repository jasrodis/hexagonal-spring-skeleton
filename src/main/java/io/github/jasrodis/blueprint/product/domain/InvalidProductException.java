package io.github.jasrodis.blueprint.product.domain;

public class InvalidProductException extends RuntimeException {

    public InvalidProductException(String message) {
        super(message);
    }
}
