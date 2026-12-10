package io.github.jasrodis.blueprint.customer.infrastructure.persistence.jooq;

import io.github.jasrodis.blueprint.common.search.FilterFields;
import io.github.jasrodis.blueprint.common.search.FindCriteria;
import io.github.jasrodis.blueprint.customer.domain.Customer;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import io.github.jasrodis.blueprint.customer.domain.CustomerName;
import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;
import io.github.jasrodis.blueprint.customer.infrastructure.persistence.CustomerFilterFields;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;
import org.jooq.impl.DSL;
import org.jooq.impl.SQLDataType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output adapter: implements the domain port with the jOOQ query DSL. It uses the dynamic DSL, so there is no code
 * generation and no database is needed at build time. Names are unquoted to match the Liquibase schema.
 */
@RequiredArgsConstructor
public class CustomerRepositoryJooqAdapter implements CustomerRepository {

    private static final Table<Record> CUSTOMER = DSL.table(DSL.unquotedName("customer"));
    private static final Field<UUID> PK = DSL.field(DSL.unquotedName("pk"), SQLDataType.UUID);
    private static final Field<String> ID = DSL.field(DSL.unquotedName("id"), SQLDataType.VARCHAR);
    private static final Field<String> FIRST_NAME = DSL.field(DSL.unquotedName("firstname"), SQLDataType.VARCHAR);
    private static final Field<String> LAST_NAME = DSL.field(DSL.unquotedName("lastname"), SQLDataType.VARCHAR);

    @NonNull
    private final DSLContext dsl;

    @Override
    public Optional<Customer> findById(CustomerId id) {
        return dsl.select(ID, FIRST_NAME, LAST_NAME).from(CUSTOMER)
                .where(ID.eq(id.toString()))
                .fetchOptional(CustomerRepositoryJooqAdapter::toCustomer);
    }

    @Override
    public Optional<Customer> findByName(CustomerName name) {
        return dsl.select(ID, FIRST_NAME, LAST_NAME).from(CUSTOMER)
                .where(FIRST_NAME.eq(name.firstName()).and(LAST_NAME.eq(name.lastName())))
                .fetch(CustomerRepositoryJooqAdapter::toCustomer).stream().findFirst();
    }

    @Override
    public List<Customer> findAll(List<FindCriteria> criteria) {
        Condition condition = criteria.stream().map(this::toCondition).reduce(DSL.noCondition(), Condition::and);
        return dsl.select(ID, FIRST_NAME, LAST_NAME).from(CUSTOMER)
                .where(condition)
                .fetch(CustomerRepositoryJooqAdapter::toCustomer);
    }

    @Override
    public void save(Customer customer) {
        int updated = dsl.update(CUSTOMER)
                .set(FIRST_NAME, customer.name().firstName())
                .set(LAST_NAME, customer.name().lastName())
                .where(ID.eq(customer.id().toString()))
                .execute();
        if (updated == 0) {
            dsl.insertInto(CUSTOMER)
                    .set(PK, UUID.randomUUID())
                    .set(ID, customer.id().toString())
                    .set(FIRST_NAME, customer.name().firstName())
                    .set(LAST_NAME, customer.name().lastName())
                    .execute();
        }
    }

    @Override
    public void delete(CustomerId id) {
        dsl.deleteFrom(CUSTOMER).where(ID.eq(id.toString())).execute();
    }

    private Condition toCondition(FindCriteria criteria) {
        Field<String> field = switch (CustomerFilterFields.COLUMNS.storageNameOf(criteria)) {
            case "firstname" -> FIRST_NAME;
            default -> LAST_NAME;
        };
        String value = criteria.getValue().toString();
        return switch (criteria.getOperation()) {
            case ">" -> field.ge(value);
            case "<" -> field.le(value);
            default -> field.like(FilterFields.escapeLike(value) + "%", '\\');
        };
    }

    private static Customer toCustomer(org.jooq.Record3<String, String, String> row) {
        return Customer.restore(CustomerId.parse(row.value1()), new CustomerName(row.value2(), row.value3()));
    }
}
