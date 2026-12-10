package io.github.jasrodis.blueprint.product.application;

import io.github.jasrodis.blueprint.product.application.command.ChangeProductPriceCommand;
import io.github.jasrodis.blueprint.product.application.command.RegisterProductCommand;
import io.github.jasrodis.blueprint.product.application.command.ProductCommands;
import io.github.jasrodis.blueprint.product.application.command.ProductCommandService;
import io.github.jasrodis.blueprint.product.domain.InvalidProductException;
import io.github.jasrodis.blueprint.product.domain.ProductDiscontinuedException;
import io.github.jasrodis.blueprint.product.domain.ProductId;
import io.github.jasrodis.blueprint.product.domain.ProductNotFoundException;
import io.github.jasrodis.blueprint.product.domain.ProductStatus;
import io.github.jasrodis.blueprint.product.domain.SkuAlreadyUsedException;
import io.github.jasrodis.blueprint.product.domain.SkuUniqueness;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static io.github.jasrodis.blueprint.product.domain.TestProduct.TEST_PRODUCT_ID;
import static io.github.jasrodis.blueprint.product.domain.TestProduct.euros;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Command side with no Spring and no database. */
class ProductCommandServiceTest {

    InMemoryProductRepository repository = new InMemoryProductRepository();
    ProductCommands commands;

    @BeforeEach
    void setUp() {
        commands = new ProductCommandService(repository, () -> TEST_PRODUCT_ID, new SkuUniqueness(repository));
    }

    private ProductId register() {
        return commands.register(new RegisterProductCommand("BOOK-0001", "Domain-Driven Design", new BigDecimal("59.90"), "EUR"));
    }

    @Test
    void should_register_a_product() {
        assertThat(register()).isEqualTo(TEST_PRODUCT_ID);

        assertThat(repository.store.get(TEST_PRODUCT_ID).price()).isEqualTo(euros("59.90"));
    }

    @Test
    void should_not_register_two_products_with_the_same_sku() {
        register();

        assertThatThrownBy(this::register).isInstanceOf(SkuAlreadyUsedException.class);
    }

    @Test
    void should_not_register_an_invalid_product() {
        assertThatThrownBy(() -> commands.register(new RegisterProductCommand("bad sku", "x", BigDecimal.ONE, "EUR")))
                .isInstanceOf(InvalidProductException.class);
        assertThat(repository.store).isEmpty();
    }

    @Test
    void should_change_the_price() {
        register();

        commands.changePrice(new ChangeProductPriceCommand(TEST_PRODUCT_ID, new BigDecimal("49.90"), "EUR"));

        assertThat(repository.store.get(TEST_PRODUCT_ID).price()).isEqualTo(euros("49.90"));
    }

    @Test
    void should_discontinue_and_then_refuse_every_change() {
        register();

        commands.discontinue(TEST_PRODUCT_ID);

        assertThat(repository.store.get(TEST_PRODUCT_ID).status()).isEqualTo(ProductStatus.DISCONTINUED);
        assertThatThrownBy(() -> commands.changePrice(new ChangeProductPriceCommand(TEST_PRODUCT_ID, BigDecimal.ONE, "EUR")))
                .isInstanceOf(ProductDiscontinuedException.class);
    }

    @Test
    void should_fail_on_an_unknown_product() {
        assertThatThrownBy(() -> commands.discontinue(TEST_PRODUCT_ID)).isInstanceOf(ProductNotFoundException.class);
        assertThatThrownBy(() -> commands.changePrice(new ChangeProductPriceCommand(TEST_PRODUCT_ID, BigDecimal.ONE, "EUR")))
                .isInstanceOf(ProductNotFoundException.class);
    }
}
