package io.github.jasrodis.blueprint.customer.infrastructure.persistence;

import io.github.jasrodis.blueprint.common.infrastructure.persistence.SpecificationBuilder;
import io.github.jasrodis.blueprint.common.util.search.FindCriteria;
import io.github.jasrodis.blueprint.customer.domain.Customer;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import io.github.jasrodis.blueprint.customer.domain.CustomerName;
import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/** Output adapter: implements the domain port with Spring Data JPA. */
@RequiredArgsConstructor
public class CustomerRepositoryJpaAdapter implements CustomerRepository {

    private final JpaCustomerRepository repository;
    private final Supplier<UUID> pkSupplier = UUID::randomUUID;

    @Override
    public Optional<Customer> findById(CustomerId id) {
        return findEntity(id).map(CustomerPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Customer> findByName(CustomerName name) {
        return repository.findByFirstNameAndLastName(name.firstName(), name.lastName()).stream()
                .findFirst()
                .map(CustomerPersistenceMapper::toDomain);
    }

    @Override
    public List<Customer> findAll(List<FindCriteria> criteria) {
        SpecificationBuilder<JpaCustomer> builder = new SpecificationBuilder<>();
        criteria.forEach(builder::with);
        return repository.findAll(builder.build().orElse(null)).stream()
                .map(CustomerPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public void save(Customer customer) {
        JpaCustomer entity = findEntity(customer.id())
                .map(existing -> CustomerPersistenceMapper.copyInto(existing, customer))
                .orElseGet(() -> CustomerPersistenceMapper.toEntity(customer, pkSupplier.get()));
        repository.save(entity);
    }

    @Override
    public void delete(CustomerId id) {
        findEntity(id).ifPresent(entity -> repository.deleteById(entity.getPk()));
    }

    private Optional<JpaCustomer> findEntity(CustomerId id) {
        return repository.findByLogicalId(id).stream().findFirst();
    }
}
