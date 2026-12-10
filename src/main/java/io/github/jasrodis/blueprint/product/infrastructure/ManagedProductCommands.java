package io.github.jasrodis.blueprint.product.infrastructure;

import io.github.jasrodis.blueprint.product.application.command.ChangeProductPriceCommand;
import io.github.jasrodis.blueprint.product.application.command.ProductCommands;
import io.github.jasrodis.blueprint.product.application.command.RegisterProductCommand;
import io.github.jasrodis.blueprint.product.domain.ProductId;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;

/** Adds a write transaction and the ADMIN role check around the framework-free command side. */
@PreAuthorize("hasRole('ADMIN')")
@Transactional
@RequiredArgsConstructor
public class ManagedProductCommands implements ProductCommands {

    @NonNull
    private final ProductCommands delegate;

    @Override
    public ProductId register(RegisterProductCommand command) {
        return delegate.register(command);
    }

    @Override
    public void changePrice(ChangeProductPriceCommand command) {
        delegate.changePrice(command);
    }

    @Override
    public void discontinue(ProductId id) {
        delegate.discontinue(id);
    }
}
