package io.github.jasrodis.blueprint.customer.domain;

public class CustomerAlreadyExistException extends RuntimeException {

    public CustomerAlreadyExistException(CustomerName name) {
        super(String.format("customer %s %s already exists.", name.firstName(), name.lastName()));
    }
}
