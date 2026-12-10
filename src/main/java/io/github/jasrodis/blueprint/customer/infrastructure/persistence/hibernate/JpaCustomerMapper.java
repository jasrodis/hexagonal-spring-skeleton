package io.github.jasrodis.blueprint.customer.infrastructure.persistence.hibernate;

import io.github.jasrodis.blueprint.customer.domain.Customer;
import io.github.jasrodis.blueprint.customer.domain.CustomerName;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.UUID;

/** Converts between the JPA representation and the domain. The domain never sees JPA types. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class JpaCustomerMapper {

    static JpaCustomer toEntity(Customer customer, UUID pk) {
        return copyInto(new JpaCustomer(pk, null, null, null), customer);
    }

    static JpaCustomer copyInto(JpaCustomer entity, Customer customer) {
        entity.setLogicalId(customer.id());
        entity.setFirstName(customer.name().firstName());
        entity.setLastName(customer.name().lastName());
        return entity;
    }

    static Customer toDomain(JpaCustomer entity) {
        return Customer.restore(entity.getLogicalId(), new CustomerName(entity.getFirstName(), entity.getLastName()));
    }
}
