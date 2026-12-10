package io.github.jasrodis.blueprint.product.api.rest;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record ChangePriceRequest(BigDecimal price, String currency) {
}
