package io.github.jasrodis.blueprint.customer.application;

import io.github.jasrodis.blueprint.common.search.FindCriteria;
import io.github.jasrodis.blueprint.customer.domain.Customer;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import io.github.jasrodis.blueprint.customer.domain.CustomerName;
import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Test double for the repository port: lets use cases be tested without a database. */
public class InMemoryCustomerRepository implements CustomerRepository {

    public final Map<CustomerId, Customer> store = new LinkedHashMap<>();

    @Override
    public Optional<Customer> findById(CustomerId id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<Customer> findByName(CustomerName name) {
        return store.values().stream().filter(customer -> customer.name().equals(name)).findFirst();
    }

    @Override
    public List<Customer> findAll(List<FindCriteria> criteria) {
        return List.copyOf(store.values());
    }

    @Override
    public void save(Customer customer) {
        store.put(customer.id(), customer);
    }

    @Override
    public void delete(CustomerId id) {
        store.remove(id);
    }
}
