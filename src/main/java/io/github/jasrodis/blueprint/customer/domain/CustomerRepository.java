package io.github.jasrodis.blueprint.customer.domain;

import io.github.jasrodis.blueprint.common.util.search.FindCriteria;

import java.util.List;
import java.util.Optional;

/** Output port: stores {@link Customer} aggregates. Implemented by an adapter in the infrastructure layer. */
public interface CustomerRepository {

    Optional<Customer> findById(CustomerId id);

    Optional<Customer> findByName(CustomerName name);

    List<Customer> findAll(List<FindCriteria> criteria);

    /** Inserts the customer, or updates it when a customer with the same id exists. */
    void save(Customer customer);

    void delete(CustomerId id);
}
