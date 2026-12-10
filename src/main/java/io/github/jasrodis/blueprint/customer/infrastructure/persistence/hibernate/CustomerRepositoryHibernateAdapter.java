package io.github.jasrodis.blueprint.customer.infrastructure.persistence.hibernate;

import io.github.jasrodis.blueprint.common.persistence.SpecificationBuilder;
import io.github.jasrodis.blueprint.common.search.FindCriteria;
import io.github.jasrodis.blueprint.customer.domain.Customer;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import io.github.jasrodis.blueprint.customer.domain.CustomerName;
import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;
import io.github.jasrodis.blueprint.customer.infrastructure.persistence.CustomerFilterFields;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/** Output adapter: implements the domain port with Spring Data JPA. */
@RequiredArgsConstructor
public class CustomerRepositoryHibernateAdapter implements CustomerRepository {

    private final JpaCustomerRepository repository;
    private final Supplier<UUID> pkSupplier = UUID::randomUUID;

    @Override
    public Optional<Customer> findById(CustomerId id) {
        return findEntity(id).map(JpaCustomerMapper::toDomain);
    }

    @Override
    public Optional<Customer> findByName(CustomerName name) {
        return repository.findByFirstNameAndLastName(name.firstName(), name.lastName()).stream()
                .findFirst()
                .map(JpaCustomerMapper::toDomain);
    }

    @Override
    public List<Customer> findAll(List<FindCriteria> criteria) {
        SpecificationBuilder<JpaCustomer> builder = new SpecificationBuilder<>(CustomerFilterFields.ATTRIBUTES);
        criteria.forEach(builder::with);
        List<JpaCustomer> entities = builder.build()
                .map(repository::findAll)
                .orElseGet(repository::findAll);
        return entities.stream().map(JpaCustomerMapper::toDomain).toList();
    }

    @Override
    public void save(Customer customer) {
        JpaCustomer entity = findEntity(customer.id())
                .map(existing -> JpaCustomerMapper.copyInto(existing, customer))
                .orElseGet(() -> JpaCustomerMapper.toEntity(customer, pkSupplier.get()));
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
