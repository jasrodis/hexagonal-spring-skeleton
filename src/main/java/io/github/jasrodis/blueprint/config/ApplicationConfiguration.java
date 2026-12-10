package io.github.jasrodis.blueprint.config;

import io.github.jasrodis.blueprint.customer.config.CustomerConfiguration;
import io.github.jasrodis.blueprint.product.config.ProductConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/** Root of the programmatic configuration. Import the configuration of each feature here. */
@Configuration(proxyBeanMethods = false)
@Import({CustomerConfiguration.class, ProductConfiguration.class})
public class ApplicationConfiguration {
}
