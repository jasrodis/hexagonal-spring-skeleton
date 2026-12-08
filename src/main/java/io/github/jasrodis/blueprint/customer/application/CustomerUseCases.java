package io.github.jasrodis.blueprint.customer.application;

import io.github.jasrodis.blueprint.common.util.search.FindCriteria;
import io.github.jasrodis.blueprint.customer.domain.Customer;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;

import java.util.List;

/** Input port: what the application can do for its clients. The API layer depends on this interface only. */
public interface CustomerUseCases {

    Customer get(CustomerId id);

    List<Customer> list(List<FindCriteria> criteria);

    CustomerId register(RegisterCustomerCommand command);

    void rename(RenameCustomerCommand command);

    void remove(CustomerId id);
}
