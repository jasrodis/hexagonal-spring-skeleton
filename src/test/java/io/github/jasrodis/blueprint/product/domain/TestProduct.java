package io.github.jasrodis.blueprint.product.domain;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TestProduct {
    public static final ProductId TEST_PRODUCT_ID = ProductId.parse("0b1f2c3d-4e5f-4a6b-8c7d-9e0f1a2b3c4d");

    public static Money euros(String amount) {
        return new Money(new BigDecimal(amount), "EUR");
    }

    public static Product testProduct() {
        return Product.register(TEST_PRODUCT_ID, new Sku("BOOK-0001"), new ProductName("Domain-Driven Design"), euros("59.90"));
    }
}
