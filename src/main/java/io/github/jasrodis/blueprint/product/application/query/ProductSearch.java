package io.github.jasrodis.blueprint.product.application.query;

import io.github.jasrodis.blueprint.product.domain.ProductStatus;
import lombok.Builder;
import lombok.Value;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/** A product search: optional filters, a sort order, and a page. Missing or out-of-range values get defaults. */
@Value
@Accessors(fluent = true)
public class ProductSearch {

    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    String nameContains;
    ProductStatus status;
    BigDecimal minPrice;
    BigDecimal maxPrice;
    ProductSort sort;
    int page;
    int size;

    @Builder
    public ProductSearch(String nameContains, ProductStatus status, BigDecimal minPrice, BigDecimal maxPrice,
                         ProductSort sort, Integer page, Integer size) {
        this.nameContains = nameContains == null || nameContains.isBlank() ? null : nameContains.strip();
        this.status = status;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.sort = sort == null ? ProductSort.NAME_ASC : sort;
        this.page = page == null ? 0 : Math.max(page, 0);
        this.size = size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
    }
}
