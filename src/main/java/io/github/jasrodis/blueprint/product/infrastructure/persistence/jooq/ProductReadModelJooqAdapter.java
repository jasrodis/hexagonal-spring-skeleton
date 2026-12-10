package io.github.jasrodis.blueprint.product.infrastructure.persistence.jooq;

import io.github.jasrodis.blueprint.common.search.Page;
import io.github.jasrodis.blueprint.product.application.query.ProductReadModel;
import io.github.jasrodis.blueprint.product.application.query.ProductSearch;
import io.github.jasrodis.blueprint.product.application.query.ProductView;
import io.github.jasrodis.blueprint.product.domain.ProductId;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.OrderField;
import org.jooq.Record;
import org.jooq.Table;
import org.jooq.impl.DSL;
import org.jooq.impl.SQLDataType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output adapter of the query side: reads display-ready rows with jOOQ and never loads the aggregate. It uses the
 * dynamic DSL, so there is no code generation.
 */
@RequiredArgsConstructor
public class ProductReadModelJooqAdapter implements ProductReadModel {

    private static final Table<Record> PRODUCT = DSL.table(DSL.unquotedName("product"));
    private static final Field<UUID> ID = DSL.field(DSL.unquotedName("id"), SQLDataType.UUID);
    private static final Field<String> SKU = DSL.field(DSL.unquotedName("sku"), SQLDataType.VARCHAR);
    private static final Field<String> NAME = DSL.field(DSL.unquotedName("name"), SQLDataType.VARCHAR);
    private static final Field<BigDecimal> PRICE = DSL.field(DSL.unquotedName("price_amount"), SQLDataType.NUMERIC);
    private static final Field<String> CURRENCY = DSL.field(DSL.unquotedName("price_currency"), SQLDataType.VARCHAR);
    private static final Field<String> STATUS = DSL.field(DSL.unquotedName("status"), SQLDataType.VARCHAR);

    @NonNull
    private final DSLContext dsl;

    @Override
    public Optional<ProductView> findById(ProductId id) {
        return dsl.select(ID, SKU, NAME, PRICE, CURRENCY, STATUS).from(PRODUCT)
                .where(ID.eq(id.value()))
                .fetchOptional(ProductReadModelJooqAdapter::toView);
    }

    @Override
    public Page<ProductView> search(ProductSearch search) {
        Condition condition = conditionOf(search);
        long total = dsl.fetchCount(PRODUCT, condition);
        List<ProductView> items = dsl.select(ID, SKU, NAME, PRICE, CURRENCY, STATUS).from(PRODUCT)
                .where(condition)
                .orderBy(orderOf(search))
                .limit(search.size())
                .offset(search.page() * search.size())
                .fetch(ProductReadModelJooqAdapter::toView);
        return new Page<>(items, search.page(), search.size(), total);
    }

    private static Condition conditionOf(ProductSearch search) {
        Condition condition = DSL.noCondition();
        if (search.nameContains() != null) {
            condition = condition.and(NAME.containsIgnoreCase(search.nameContains()));
        }
        if (search.status() != null) {
            condition = condition.and(STATUS.eq(search.status().name()));
        }
        if (search.minPrice() != null) {
            condition = condition.and(PRICE.ge(search.minPrice()));
        }
        if (search.maxPrice() != null) {
            condition = condition.and(PRICE.le(search.maxPrice()));
        }
        return condition;
    }

    private static List<OrderField<?>> orderOf(ProductSearch search) {
        // The id is the last key so that pages are stable when the sort key has ties.
        return switch (search.sort()) {
            case NAME_ASC -> List.of(NAME.asc(), ID.asc());
            case PRICE_ASC -> List.of(PRICE.asc(), ID.asc());
            case PRICE_DESC -> List.of(PRICE.desc(), ID.asc());
        };
    }

    private static ProductView toView(Record row) {
        return ProductView.builder()
                .id(row.get(ID).toString())
                .sku(row.get(SKU))
                .name(row.get(NAME))
                .price(row.get(PRICE))
                .currency(row.get(CURRENCY))
                .status(row.get(STATUS))
                .build();
    }
}
