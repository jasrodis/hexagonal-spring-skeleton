package io.github.jasrodis.blueprint.product.api.rest;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record ProductResponse(String id, String sku, String name, BigDecimal price, String currency, String status) {
}
