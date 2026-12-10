package io.github.jasrodis.blueprint.product.api.rest;

import lombok.Builder;

import java.util.List;

@Builder
public record ProductPageResponse(List<ProductResponse> items, int page, int size, long total, int totalPages) {
}
