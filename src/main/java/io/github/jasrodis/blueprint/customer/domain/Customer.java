package io.github.jasrodis.blueprint.customer.domain;

import java.util.Objects;

/**
 * Aggregate root. A customer is identified by its {@link CustomerId} and always has a valid {@link CustomerName}.
 * State changes go through the methods of this class so that the invariants hold.
 */
public class Customer {

    private final CustomerId id;
    private CustomerName name;

    private Customer(CustomerId id, CustomerName name) {
        this.id = Objects.requireNonNull(id, "customer id is required");
        this.name = Objects.requireNonNull(name, "customer name is required");
    }

    /** Creates a new customer. */
    public static Customer register(CustomerId id, CustomerName name) {
        return new Customer(id, name);
    }

    /** Rebuilds a customer that was stored earlier. For repository adapters only. */
    public static Customer restore(CustomerId id, CustomerName name) {
        return new Customer(id, name);
    }

    public void rename(CustomerName newName) {
        this.name = Objects.requireNonNull(newName, "customer name is required");
    }

    public CustomerId id() {
        return id;
    }

    public CustomerName name() {
        return name;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Customer customer && id.equals(customer.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Customer[" + id + ", " + name + "]";
    }
}
