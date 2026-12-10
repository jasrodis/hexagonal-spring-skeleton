package io.github.jasrodis.blueprint.product.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;


import java.math.BigDecimal;

import static io.github.jasrodis.blueprint.product.domain.TestProduct.euros;
import static io.github.jasrodis.blueprint.product.domain.TestProduct.testProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    @Test
    void should_register_an_active_product() {
        Product product = testProduct();

        assertThat(product.status()).isEqualTo(ProductStatus.ACTIVE);
        assertThat(product.price()).isEqualTo(euros("59.90"));
        assertThat(product.sku()).hasToString("BOOK-0001");
    }

    @Test
    void should_change_the_price_in_the_same_currency() {
        Product product = testProduct();

        product.changePrice(euros("49.9"));

        assertThat(product.price()).isEqualTo(euros("49.90"));
    }

    @Test
    void should_not_change_the_currency_of_the_price() {
        assertThatThrownBy(() -> testProduct().changePrice(new Money(new BigDecimal("49.90"), "USD")))
                .isInstanceOf(InvalidProductException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00"})
    void should_not_register_or_reprice_a_product_with_a_zero_price(String amount) {
        assertThatThrownBy(() -> Product.register(TestProduct.TEST_PRODUCT_ID, new Sku("PEN-1"), new ProductName("Pen"), euros(amount)))
                .isInstanceOf(InvalidProductException.class);
        assertThatThrownBy(() -> testProduct().changePrice(euros(amount))).isInstanceOf(InvalidProductException.class);
    }

    @Test
    void should_not_change_a_discontinued_product() {
        Product product = testProduct();
        product.discontinue();

        assertThat(product.isDiscontinued()).isTrue();
        assertThatThrownBy(() -> product.changePrice(euros("1"))).isInstanceOf(ProductDiscontinuedException.class);
        assertThatThrownBy(() -> product.rename(new ProductName("New"))).isInstanceOf(ProductDiscontinuedException.class);
        assertThatThrownBy(product::discontinue).isInstanceOf(ProductDiscontinuedException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"ab", "lower-case", "HAS SPACE", "TOO-LONG-0123456789-XYZ", "-LEADING"})
    void should_reject_an_invalid_sku(String sku) {
        assertThatThrownBy(() -> new Sku(sku)).isInstanceOf(InvalidProductException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void should_reject_a_blank_name(String name) {
        assertThatThrownBy(() -> new ProductName(name)).isInstanceOf(InvalidProductException.class);
    }

    @Test
    void should_reject_a_name_over_100_characters() {
        assertThatThrownBy(() -> new ProductName("x".repeat(101))).isInstanceOf(InvalidProductException.class);
    }

    @ParameterizedTest
    @CsvSource({"-1,EUR", "1.234,EUR", "1,ZZZ", "1,''"})
    void should_reject_an_invalid_money(String amount, String currency) {
        assertThatThrownBy(() -> new Money(new BigDecimal(amount), currency)).isInstanceOf(InvalidProductException.class);
    }

    @Test
    void should_compare_money_by_value_whatever_the_scale() {
        assertThat(new Money(new BigDecimal("5"), "eur")).isEqualTo(new Money(new BigDecimal("5.00"), "EUR"));
    }
}
