package io.github.jasrodis.blueprint.product.config.persistence;

import io.github.jasrodis.blueprint.product.application.query.ProductReadModel;
import io.github.jasrodis.blueprint.product.domain.ProductRepository;
import io.github.jasrodis.blueprint.product.infrastructure.persistence.hibernate.JpaProduct;
import io.github.jasrodis.blueprint.product.infrastructure.persistence.hibernate.JpaProductRepository;
import io.github.jasrodis.blueprint.product.infrastructure.persistence.hibernate.ProductRepositoryHibernateAdapter;
import io.github.jasrodis.blueprint.product.infrastructure.persistence.jooq.ProductReadModelJooqAdapter;
import org.jooq.DSLContext;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** The two sides use two technologies: Hibernate writes the aggregate, jOOQ reads the read model. */
@EntityScan(basePackageClasses = JpaProduct.class)
@EnableJpaRepositories(basePackageClasses = JpaProductRepository.class)
@Configuration(proxyBeanMethods = false)
public class ProductPersistenceConfiguration {

    @Bean
    public ProductRepository productRepository(JpaProductRepository repository) {
        return new ProductRepositoryHibernateAdapter(repository);
    }

    @Bean
    public ProductReadModel productReadModel(DSLContext dsl) {
        return new ProductReadModelJooqAdapter(dsl);
    }
}
