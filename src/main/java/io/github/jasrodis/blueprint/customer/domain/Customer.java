package io.github.jasrodis.blueprint.customer.domain;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * Aggregate root. A customer is identified by its {@link CustomerId} and always has a valid {@link CustomerName}.
 * State changes go through the methods of this class so that the invariants hold: it has no setters and no builder.
 */
@Getter
@Accessors(fluent = true)
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Customer {

    @EqualsAndHashCode.Include
    @NonNull
    private final CustomerId id;

    @NonNull
    private CustomerName name;

    /** Creates a new customer. */
    public static Customer register(CustomerId id, CustomerName name) {
        return new Customer(id, name);
    }

    /** Rebuilds a customer that was stored earlier. For repository adapters only. */
    public static Customer restore(CustomerId id, CustomerName name) {
        return new Customer(id, name);
    }

    public void rename(@NonNull CustomerName newName) {
        this.name = newName;
    }
}
