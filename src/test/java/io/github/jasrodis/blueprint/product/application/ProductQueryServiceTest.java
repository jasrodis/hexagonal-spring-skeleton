package io.github.jasrodis.blueprint.product.application;

import io.github.jasrodis.blueprint.product.application.query.ProductSort;
import io.github.jasrodis.blueprint.product.application.query.ProductSearch;
import io.github.jasrodis.blueprint.product.application.query.ProductQueryService;
import io.github.jasrodis.blueprint.product.application.query.ProductReadModel;
import io.github.jasrodis.blueprint.product.application.query.ProductView;
import io.github.jasrodis.blueprint.common.search.Page;
import io.github.jasrodis.blueprint.product.domain.ProductNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Optional;

import static io.github.jasrodis.blueprint.product.domain.TestProduct.TEST_PRODUCT_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductQueryServiceTest {

    static final ProductView VIEW = ProductView.builder().id(TEST_PRODUCT_ID.toString()).sku("BOOK-0001").build();

    /** The query side needs only the read model: it never touches the aggregate or its repository. */
    ProductReadModel readModel = new ProductReadModel() {
        @Override
        public Optional<ProductView> findById(io.github.jasrodis.blueprint.product.domain.ProductId id) {
            return id.equals(TEST_PRODUCT_ID) ? Optional.of(VIEW) : Optional.empty();
        }

        @Override
        public Page<ProductView> search(ProductSearch search) {
            return new Page<>(List.of(VIEW), search.page(), search.size(), 41);
        }
    };
    ProductQueryService queries = new ProductQueryService(readModel);

    @Test
    void should_return_the_read_model_of_a_product() {
        assertThat(queries.get(TEST_PRODUCT_ID)).isEqualTo(VIEW);
    }

    @Test
    void should_fail_on_an_unknown_product() {
        assertThatThrownBy(() -> queries.get(io.github.jasrodis.blueprint.product.domain.ProductId.parse("00000000-0000-0000-0000-000000000000")))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void should_compute_the_number_of_pages() {
        assertThat(queries.search(ProductSearch.builder().size(20).build()).totalPages()).isEqualTo(3);
    }

    @ParameterizedTest
    @CsvSource({",,0,20", "-5,0,0,20", "3,1000,3,100", "2,15,2,15"})
    void should_apply_defaults_and_limits_to_the_page(Integer page, Integer size, int expectedPage, int expectedSize) {
        ProductSearch search = ProductSearch.builder().page(page).size(size).build();

        assertThat(search.page()).isEqualTo(expectedPage);
        assertThat(search.size()).isEqualTo(expectedSize);
        assertThat(search.sort()).isEqualTo(ProductSort.NAME_ASC);
    }
}
