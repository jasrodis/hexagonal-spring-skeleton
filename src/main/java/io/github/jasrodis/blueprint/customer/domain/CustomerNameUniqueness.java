package io.github.jasrodis.blueprint.customer.domain;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

/** Domain service: two customers cannot have the same name. */
@RequiredArgsConstructor
public class CustomerNameUniqueness {

    @NonNull
    private final CustomerRepository repository;

    /**
     * @param name the name to check
     * @param owner the customer that wants the name, or null for a customer that is not registered yet
     * @throws CustomerAlreadyExistException when another customer already has the name
     */
    public void ensureAvailable(CustomerName name, CustomerId owner) {
        repository.findByName(name)
                .filter(existing -> !existing.id().equals(owner))
                .ifPresent(existing -> {
                    throw new CustomerAlreadyExistException(name);
                });
    }
}
