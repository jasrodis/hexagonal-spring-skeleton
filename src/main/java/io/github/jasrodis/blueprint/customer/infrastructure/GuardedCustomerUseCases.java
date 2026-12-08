package io.github.jasrodis.blueprint.customer.infrastructure;

import io.github.jasrodis.blueprint.common.util.search.FindCriteria;
import io.github.jasrodis.blueprint.customer.application.CustomerUseCases;
import io.github.jasrodis.blueprint.customer.application.RegisterCustomerCommand;
import io.github.jasrodis.blueprint.customer.application.RenameCustomerCommand;
import io.github.jasrodis.blueprint.customer.domain.Customer;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Decorator that adds the cross-cutting concerns Spring provides, transactions and role checks, around the
 * framework-free use cases. This keeps the application layer independent of Spring.
 */
@PreAuthorize("hasAnyRole('USER','ADMIN')")
public class GuardedCustomerUseCases implements CustomerUseCases {

    private final CustomerUseCases delegate;

    public GuardedCustomerUseCases(CustomerUseCases delegate) {
        this.delegate = delegate;
    }

    @Override
    @Transactional(readOnly = true)
    public Customer get(CustomerId id) {
        return delegate.get(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customer> list(List<FindCriteria> criteria) {
        return delegate.list(criteria);
    }

    @Override
    @Transactional
    public CustomerId register(RegisterCustomerCommand command) {
        return delegate.register(command);
    }

    @Override
    @Transactional
    public void rename(RenameCustomerCommand command) {
        delegate.rename(command);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void remove(CustomerId id) {
        delegate.remove(id);
    }
}
