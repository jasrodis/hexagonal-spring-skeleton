package io.github.jasrodis.blueprint.product.api.rest;

import io.github.jasrodis.blueprint.product.application.query.ProductQueries;
import io.github.jasrodis.blueprint.product.application.query.ProductSearch;
import io.github.jasrodis.blueprint.product.application.query.ProductSort;
import io.github.jasrodis.blueprint.product.domain.ProductStatus;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.UUID;

/** Query side of the product API: only reads, from the read model. Changes are in {@link ProductCommandController}. */
@RestController
@RequestMapping(path = "/products", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ProductQueryController {

    @NonNull
    private final ProductQueries queries;

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable UUID id) {
        return ProductRestMapper.toResponse(queries.get(ProductRestMapper.toId(id)));
    }

    @GetMapping
    public ProductPageResponse search(@RequestParam(required = false) String q,
                                      @RequestParam(required = false) ProductStatus status,
                                      @RequestParam(required = false) BigDecimal minPrice,
                                      @RequestParam(required = false) BigDecimal maxPrice,
                                      @RequestParam(required = false) ProductSort sort,
                                      @RequestParam(required = false) Integer page,
                                      @RequestParam(required = false) Integer size) {
        return ProductRestMapper.toResponse(queries.search(ProductSearch.builder()
                .nameContains(q).status(status).minPrice(minPrice).maxPrice(maxPrice)
                .sort(sort).page(page).size(size).build()));
    }
}
