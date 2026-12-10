package io.github.jasrodis.blueprint.product.config;

import io.github.jasrodis.blueprint.product.config.persistence.ProductPersistenceConfiguration;
import io.github.jasrodis.blueprint.product.config.usecases.ProductApplicationConfiguration;
import io.github.jasrodis.blueprint.product.config.web.ProductApiConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Wires the product feature, a CQRS example: commands go through the aggregate, queries go through a read model.
 * It needs a database, so it is off when {@code app.persistence=none}.
 */
@ConditionalOnExpression("!'${app.persistence:hibernate}'.equals('none')")
@Configuration(proxyBeanMethods = false)
@Import({ProductApplicationConfiguration.class, ProductApiConfiguration.class, ProductPersistenceConfiguration.class})
public class ProductConfiguration {
}
