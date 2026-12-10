package io.github.jasrodis.blueprint.common.search;

import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.Map;
import java.util.Set;

/**
 * Allowlist of the fields a client may filter on, mapped to storage names. Persistence adapters validate filters
 * with it, so clients cannot reach other columns or attributes. Every adapter applies the same semantics.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class FilterFields {

    public static final Set<String> OPERATIONS = Set.of(":", "<", ">");

    @NonNull
    private final Map<String, String> columns;

    /** @param columns the filter field names mapped to the column or attribute names of the storage */
    public static FilterFields of(Map<String, String> columns) {
        return new FilterFields(Map.copyOf(columns));
    }

    /** @return the storage name of the criteria field
     * @throws InvalidFilterException when the field or the operation is not allowed */
    public String storageNameOf(FindCriteria criteria) {
        if (!OPERATIONS.contains(criteria.getOperation())) {
            throw new InvalidFilterException("unsupported operation '" + criteria.getOperation() + "'");
        }
        String name = columns.get(criteria.getKey());
        if (name == null) {
            throw new InvalidFilterException("unknown filter field '" + criteria.getKey() + "'");
        }
        return name;
    }

    /** Escapes the wildcards of a LIKE pattern with a backslash, so ':' means "starts with" in every adapter. */
    public static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
