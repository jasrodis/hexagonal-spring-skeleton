package io.github.jasrodis.blueprint.product.infrastructure;

import io.github.jasrodis.blueprint.common.search.Page;
import io.github.jasrodis.blueprint.product.application.query.ProductReadModel;
import io.github.jasrodis.blueprint.product.application.query.ProductSearch;
import io.github.jasrodis.blueprint.product.application.query.ProductSort;
import io.github.jasrodis.blueprint.product.application.query.ProductView;
import io.github.jasrodis.blueprint.product.config.persistence.ProductPersistenceConfiguration;
import io.github.jasrodis.blueprint.product.domain.Product;
import io.github.jasrodis.blueprint.product.domain.ProductId;
import io.github.jasrodis.blueprint.product.domain.ProductName;
import io.github.jasrodis.blueprint.product.domain.ProductRepository;
import io.github.jasrodis.blueprint.product.domain.ProductStatus;
import io.github.jasrodis.blueprint.product.domain.Sku;
import io.github.jasrodis.blueprint.support.PostgresTestConfiguration;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jooq.autoconfigure.JooqAutoConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.UUID;

import static io.github.jasrodis.blueprint.product.domain.TestProduct.euros;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Both sides of the product storage on one database: the command side writes the aggregate with Hibernate, and the
 * query side reads the read model with jOOQ. The tests prove that the two see the same rows.
 */
@ActiveProfiles("test")
@Import({ProductPersistenceConfiguration.class, PostgresTestConfiguration.class})
@ImportAutoConfiguration(JooqAutoConfiguration.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DataJpaTest
class ProductPersistenceIT {

    @Autowired
    ProductRepository repository;
    @Autowired
    ProductReadModel readModel;
    @Autowired
    EntityManager entityManager;

    private Product saved(String sku, String name, String price) {
        Product product = Product.register(new ProductId(UUID.randomUUID()), new Sku(sku), new ProductName(name), euros(price));
        repository.save(product);
        return product;
    }

    private void flush() {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void should_store_and_reload_the_aggregate() {
        Product product = saved("BOOK-0001", "Domain-Driven Design", "59.90");
        flush();

        Product reloaded = repository.findById(product.id()).orElseThrow();

        assertThat(reloaded).isEqualTo(product);
        assertThat(reloaded.price()).isEqualTo(euros("59.90"));
        assertThat(repository.findBySku(new Sku("BOOK-0001"))).contains(product);
        assertThat(repository.findBySku(new Sku("NOPE-1"))).isEmpty();
    }

    @Test
    void should_update_an_existing_aggregate() {
        Product product = saved("BOOK-0001", "Domain-Driven Design", "59.90");
        flush();

        Product loaded = repository.findById(product.id()).orElseThrow();
        loaded.changePrice(euros("49.90"));
        loaded.discontinue();
        repository.save(loaded);
        flush();

        Product reloaded = repository.findById(product.id()).orElseThrow();
        assertThat(reloaded.price()).isEqualTo(euros("49.90"));
        assertThat(reloaded.status()).isEqualTo(ProductStatus.DISCONTINUED);
    }

    @Test
    void should_read_what_the_command_side_wrote() {
        Product product = saved("BOOK-0001", "Domain-Driven Design", "59.90");
        flush();

        ProductView view = readModel.findById(product.id()).orElseThrow();

        assertThat(view.id()).isEqualTo(product.id().toString());
        assertThat(view.sku()).isEqualTo("BOOK-0001");
        assertThat(view.price()).isEqualByComparingTo(new BigDecimal("59.90"));
        assertThat(view.currency()).isEqualTo("EUR");
        assertThat(view.status()).isEqualTo("ACTIVE");
        assertThat(readModel.findById(new ProductId(UUID.randomUUID()))).isEmpty();
    }

    @Test
    void should_search_filter_sort_and_page() {
        saved("PEN-1", "Fountain pen", "15.50");
        saved("PEN-2", "Ballpoint pen", "2.00");
        saved("BOOK-1", "Domain-Driven Design", "59.90");
        Product old = saved("PEN-3", "Old pen", "9.00");
        old.discontinue();
        repository.save(old);
        flush();

        assertThat(search(ProductSearch.builder().nameContains("PEN").build()).items())
                .extracting(ProductView::sku).containsExactly("PEN-2", "PEN-1", "PEN-3");
        assertThat(search(ProductSearch.builder().nameContains("pen").sort(ProductSort.PRICE_DESC).build()).items())
                .extracting(ProductView::sku).containsExactly("PEN-1", "PEN-3", "PEN-2");
        assertThat(search(ProductSearch.builder().status(ProductStatus.DISCONTINUED).build()).items())
                .extracting(ProductView::sku).containsExactly("PEN-3");
        assertThat(search(ProductSearch.builder().minPrice(new BigDecimal("9")).maxPrice(new BigDecimal("20")).build()).items())
                .extracting(ProductView::sku).containsExactly("PEN-1", "PEN-3");
        assertThat(search(ProductSearch.builder().nameContains("%").build()).items()).isEmpty();

        Page<ProductView> second = search(ProductSearch.builder().sort(ProductSort.PRICE_ASC).page(1).size(3).build());
        assertThat(second.items()).extracting(ProductView::sku).containsExactly("BOOK-1");
        assertThat(second.total()).isEqualTo(4);
        assertThat(second.totalPages()).isEqualTo(2);
    }

    private Page<ProductView> search(ProductSearch search) {
        return readModel.search(search);
    }
}
