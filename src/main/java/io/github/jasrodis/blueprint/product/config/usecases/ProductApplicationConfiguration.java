package io.github.jasrodis.blueprint.product.config.usecases;

import io.github.jasrodis.blueprint.product.application.command.ProductCommandService;
import io.github.jasrodis.blueprint.product.application.command.ProductCommands;
import io.github.jasrodis.blueprint.product.application.query.ProductQueries;
import io.github.jasrodis.blueprint.product.application.query.ProductQueryService;
import io.github.jasrodis.blueprint.product.application.query.ProductReadModel;
import io.github.jasrodis.blueprint.product.domain.ProductId;
import io.github.jasrodis.blueprint.product.domain.ProductIdGenerator;
import io.github.jasrodis.blueprint.product.domain.ProductRepository;
import io.github.jasrodis.blueprint.product.domain.SkuUniqueness;
import io.github.jasrodis.blueprint.product.infrastructure.ManagedProductCommands;
import io.github.jasrodis.blueprint.product.infrastructure.ManagedProductQueries;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

/** Wires the two sides: the command side uses the repository, the query side uses the read model. */
@Configuration(proxyBeanMethods = false)
public class ProductApplicationConfiguration {

    @Bean
    public ProductCommands productCommands(ProductRepository repository, ProductIdGenerator idGenerator) {
        return new ManagedProductCommands(
                new ProductCommandService(repository, idGenerator, new SkuUniqueness(repository)));
    }

    @Bean
    public ProductQueries productQueries(ProductReadModel readModel) {
        return new ManagedProductQueries(new ProductQueryService(readModel));
    }

    @Bean
    public ProductIdGenerator productIdGenerator() {
        return () -> new ProductId(UUID.randomUUID());
    }
}
