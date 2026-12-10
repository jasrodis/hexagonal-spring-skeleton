package io.github.jasrodis.blueprint.customer.application;

import io.github.jasrodis.blueprint.common.search.FindCriteria;
import io.github.jasrodis.blueprint.customer.domain.Customer;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import io.github.jasrodis.blueprint.customer.domain.CustomerIdGenerator;
import io.github.jasrodis.blueprint.customer.domain.CustomerName;
import io.github.jasrodis.blueprint.customer.domain.CustomerNameUniqueness;
import io.github.jasrodis.blueprint.customer.domain.CustomerNotFoundException;
import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Orchestrates the use cases: loads aggregates, calls their behavior, and stores them. Business rules live in the
 * domain. This class has no framework dependency. Transactions and authorization are added around it by the
 * infrastructure layer.
 */
@RequiredArgsConstructor
public class CustomerService implements CustomerUseCases {

    @NonNull
    private final CustomerRepository repository;
    @NonNull
    private final CustomerIdGenerator idGenerator;
    @NonNull
    private final CustomerNameUniqueness uniqueness;

    @Override
    public Customer get(CustomerId id) {
        return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }

    @Override
    public List<Customer> list(List<FindCriteria> criteria) {
        return repository.findAll(criteria);
    }

    @Override
    public CustomerId register(RegisterCustomerCommand command) {
        CustomerName name = new CustomerName(command.firstName(), command.lastName());
        uniqueness.ensureAvailable(name, null);
        Customer customer = Customer.register(idGenerator.next(), name);
        repository.save(customer);
        return customer.id();
    }

    @Override
    public void rename(RenameCustomerCommand command) {
        Customer customer = get(command.id());
        CustomerName name = new CustomerName(command.firstName(), command.lastName());
        uniqueness.ensureAvailable(name, customer.id());
        customer.rename(name);
        repository.save(customer);
    }

    @Override
    public void remove(CustomerId id) {
        get(id);
        repository.delete(id);
    }
}
