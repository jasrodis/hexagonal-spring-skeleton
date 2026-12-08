package io.github.jasrodis.blueprint.customer.domain;

public class InvalidCustomerNameException extends RuntimeException {

    public InvalidCustomerNameException(String message) {
        super(message);
    }
}
