package io.github.jasrodis.blueprint.customer.infrastructure.persistence;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.TEST_CUSTOMER_ID;
import static io.github.jasrodis.blueprint.customer.domain.TestCustomer.testCustomer;
import static org.assertj.core.api.Assertions.assertThat;

class CustomerPersistenceMapperTest {

    @Test
    void should_round_trip_between_domain_and_entity() {
        UUID pk = UUID.randomUUID();

        JpaCustomer entity = CustomerPersistenceMapper.toEntity(testCustomer(), pk);

        assertThat(entity).isEqualTo(new JpaCustomer(pk, TEST_CUSTOMER_ID, "John", "Doe"));
        assertThat(CustomerPersistenceMapper.toDomain(entity)).isEqualTo(testCustomer());
        assertThat(CustomerPersistenceMapper.toDomain(entity).name()).isEqualTo(testCustomer().name());
    }
}
