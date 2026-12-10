package io.github.jasrodis.blueprint.customer.infrastructure.persistence.jdbc;

import io.github.jasrodis.blueprint.common.search.FilterFields;
import io.github.jasrodis.blueprint.common.search.FindCriteria;
import io.github.jasrodis.blueprint.customer.domain.Customer;
import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import io.github.jasrodis.blueprint.customer.domain.CustomerName;
import io.github.jasrodis.blueprint.customer.domain.CustomerRepository;
import io.github.jasrodis.blueprint.customer.infrastructure.persistence.CustomerFilterFields;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Output adapter: implements the domain port with plain SQL queries and Spring's {@link JdbcClient}. */
@RequiredArgsConstructor
public class CustomerRepositoryJdbcAdapter implements CustomerRepository {

    private static final String COLUMNS = "id, firstname, lastname";

    @NonNull
    private final JdbcClient jdbc;

    @Override
    public Optional<Customer> findById(CustomerId id) {
        return jdbc.sql("select " + COLUMNS + " from customer where id = :id")
                .param("id", id.toString())
                .query(CustomerRepositoryJdbcAdapter::toCustomer)
                .optional();
    }

    @Override
    public Optional<Customer> findByName(CustomerName name) {
        return jdbc.sql("select " + COLUMNS + " from customer where firstname = :firstName and lastname = :lastName")
                .param("firstName", name.firstName())
                .param("lastName", name.lastName())
                .query(CustomerRepositoryJdbcAdapter::toCustomer)
                .list().stream().findFirst();
    }

    @Override
    public List<Customer> findAll(List<FindCriteria> criteria) {
        StringBuilder sql = new StringBuilder("select " + COLUMNS + " from customer");
        List<Object> params = new ArrayList<>();
        String separator = " where ";
        for (FindCriteria criterion : criteria) {
            // The column comes from an allowlist and the value is always a bound parameter.
            String column = CustomerFilterFields.COLUMNS.storageNameOf(criterion);
            String value = criterion.getValue().toString();
            switch (criterion.getOperation()) {
                case ">" -> sql.append(separator).append(column).append(" >= ?");
                case "<" -> sql.append(separator).append(column).append(" <= ?");
                default -> sql.append(separator).append(column).append(" like ? escape '\\'");
            }
            params.add(":".equals(criterion.getOperation()) ? FilterFields.escapeLike(value) + "%" : value);
            separator = " and ";
        }
        return jdbc.sql(sql.toString()).params(params).query(CustomerRepositoryJdbcAdapter::toCustomer).list();
    }

    @Override
    public void save(Customer customer) {
        int updated = jdbc.sql("update customer set firstname = :firstName, lastname = :lastName where id = :id")
                .param("firstName", customer.name().firstName())
                .param("lastName", customer.name().lastName())
                .param("id", customer.id().toString())
                .update();
        if (updated == 0) {
            jdbc.sql("insert into customer (pk, id, firstname, lastname) values (:pk, :id, :firstName, :lastName)")
                    .param("pk", UUID.randomUUID())
                    .param("id", customer.id().toString())
                    .param("firstName", customer.name().firstName())
                    .param("lastName", customer.name().lastName())
                    .update();
        }
    }

    @Override
    public void delete(CustomerId id) {
        jdbc.sql("delete from customer where id = :id").param("id", id.toString()).update();
    }

    private static Customer toCustomer(java.sql.ResultSet rs, int row) throws java.sql.SQLException {
        return Customer.restore(CustomerId.parse(rs.getString("id")),
                new CustomerName(rs.getString("firstname"), rs.getString("lastname")));
    }
}
