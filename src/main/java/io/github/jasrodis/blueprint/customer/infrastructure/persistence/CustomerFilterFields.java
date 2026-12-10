package io.github.jasrodis.blueprint.customer.infrastructure.persistence;

import io.github.jasrodis.blueprint.common.search.FilterFields;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Map;

/** The fields a client may use in the {@code filter} of the customer list, per kind of storage name. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CustomerFilterFields {

    /** Filter field -> JPA attribute. */
    public static final FilterFields ATTRIBUTES = FilterFields.of(Map.of("firstName", "firstName", "lastName", "lastName"));

    /** Filter field -> database column. */
    public static final FilterFields COLUMNS = FilterFields.of(Map.of("firstName", "firstname", "lastName", "lastname"));
}
