package io.github.jasrodis.blueprint.customer.infrastructure.persistence.hibernate;

import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.util.UUID;

/** Persistence representation of a customer. Converted to the domain by {@link JpaCustomerMapper}. */
@Entity(name = "customer")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JpaCustomer {

    @Id
    UUID pk;
    @Column(name = "id")
    CustomerId logicalId;
    @Column(name = "firstname")
    String firstName;
    @Column(name = "lastname")
    String lastName;
}
