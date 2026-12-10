package io.github.jasrodis.blueprint.product.api.rest;

import io.github.jasrodis.blueprint.common.search.Page;
import io.github.jasrodis.blueprint.product.application.command.ChangeProductPriceCommand;
import io.github.jasrodis.blueprint.product.application.command.RegisterProductCommand;
import io.github.jasrodis.blueprint.product.application.query.ProductView;
import io.github.jasrodis.blueprint.product.domain.ProductId;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.UUID;

/** Converts between the API representation and the application types. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ProductRestMapper {

    public static ProductId toId(UUID id) {
        return new ProductId(id);
    }

    public static RegisterProductCommand toCommand(RegisterProductRequest request) {
        return new RegisterProductCommand(request.sku(), request.name(), request.price(), request.currency());
    }

    public static ChangeProductPriceCommand toCommand(UUID id, ChangePriceRequest request) {
        return new ChangeProductPriceCommand(toId(id), request.price(), request.currency());
    }

    public static ProductResponse toResponse(ProductView view) {
        return ProductResponse.builder()
                .id(view.id())
                .sku(view.sku())
                .name(view.name())
                .price(view.price())
                .currency(view.currency())
                .status(view.status())
                .build();
    }

    public static ProductPageResponse toResponse(Page<ProductView> page) {
        return ProductPageResponse.builder()
                .items(page.items().stream().map(ProductRestMapper::toResponse).toList())
                .page(page.page())
                .size(page.size())
                .total(page.total())
                .totalPages(page.totalPages())
                .build();
    }
}
