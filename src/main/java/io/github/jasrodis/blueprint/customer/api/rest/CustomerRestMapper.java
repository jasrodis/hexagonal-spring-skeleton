package io.github.jasrodis.blueprint.customer.api.rest;

import io.github.jasrodis.blueprint.customer.application.RegisterCustomerCommand;
import io.github.jasrodis.blueprint.customer.application.RenameCustomerCommand;
import io.github.jasrodis.blueprint.customer.domain.Customer;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.UUID;

/** Converts between the API representation and the application and domain types. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CustomerRestMapper {

    public static CustomerId toId(UUID id) {
        return new CustomerId(id);
    }

    public static RegisterCustomerCommand toRegisterCommand(CustomerRequest request) {
        return new RegisterCustomerCommand(request.firstName(), request.lastName());
    }

    public static RenameCustomerCommand toRenameCommand(UUID id, CustomerRequest request) {
        return new RenameCustomerCommand(toId(id), request.firstName(), request.lastName());
    }

    public static CustomerResponse toResponse(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.id().toString())
                .firstName(customer.name().firstName())
                .lastName(customer.name().lastName())
                .build();
    }
}
