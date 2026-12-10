package io.github.jasrodis.blueprint.customer.infrastructure.persistence.hibernate;

import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaCustomerRepository
        extends JpaRepository<JpaCustomer, UUID>, JpaSpecificationExecutor<JpaCustomer> {

    List<JpaCustomer> findByLogicalId(CustomerId customerId);
    List<JpaCustomer> findByFirstNameAndLastName(String firstName, String lastName);
}
