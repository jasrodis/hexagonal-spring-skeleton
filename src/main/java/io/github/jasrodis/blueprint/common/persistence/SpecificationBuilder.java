package io.github.jasrodis.blueprint.common.persistence;

import io.github.jasrodis.blueprint.common.search.FilterFields;
import io.github.jasrodis.blueprint.common.search.FindCriteria;
import io.github.jasrodis.blueprint.common.search.InvalidFilterException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SpecificationBuilder<E> {

    private final FilterFields fields;
    private final List<Specification<E>> params = new ArrayList<>();

    /** @param fields the attributes a client may filter on */
    public SpecificationBuilder(FilterFields fields) {
        this.fields = fields;
    }

    /** @throws InvalidFilterException when the criteria names an unknown field or operation */
    public SpecificationBuilder<E> with(FindCriteria criteria) {
        params.add(SpecificationFactory.from(criteria, fields.storageNameOf(criteria)));
        return this;
    }

    public Optional<Specification<E>> build() {
        return params.stream().reduce(Specification::and);
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    private static class SpecificationFactory {

        static <E> Specification<E> from(FindCriteria criteria, String attribute) {
            String value = criteria.getValue().toString();
            return (root, query, builder) -> switch (criteria.getOperation()) {
                case ">" -> builder.greaterThanOrEqualTo(root.<String>get(attribute), value);
                case "<" -> builder.lessThanOrEqualTo(root.<String>get(attribute), value);
                default -> builder.like(root.<String>get(attribute), FilterFields.escapeLike(value) + "%", '\\');
            };
        }
    }

}
