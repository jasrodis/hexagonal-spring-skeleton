package io.github.jasrodis.blueprint.product.domain;


import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * Aggregate root of the command side. It guards the rules of a catalog product: the price is positive and keeps its
 * currency, and a discontinued product no longer changes. It has no setters and no builder.
 */
@Getter
@Accessors(fluent = true)
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Product {

    @EqualsAndHashCode.Include
    @NonNull
    private final ProductId id;
    @NonNull
    private final Sku sku;
    @NonNull
    private ProductName name;
    @NonNull
    private Money price;
    @NonNull
    private ProductStatus status;

    public static Product register(ProductId id, Sku sku, ProductName name, Money price) {
        requirePositive(price);
        return new Product(id, sku, name, price, ProductStatus.ACTIVE);
    }

    /** Rebuilds a product that was stored earlier. For repository adapters only. */
    public static Product restore(ProductId id, Sku sku, ProductName name, Money price, ProductStatus status) {
        return new Product(id, sku, name, price, status);
    }

    public void rename(@NonNull ProductName newName) {
        requireActive();
        this.name = newName;
    }

    public void changePrice(@NonNull Money newPrice) {
        requireActive();
        requirePositive(newPrice);
        if (!newPrice.currency().equals(price.currency())) {
            throw new InvalidProductException("the price must stay in " + price.currency());
        }
        this.price = newPrice;
    }

    public void discontinue() {
        requireActive();
        this.status = ProductStatus.DISCONTINUED;
    }

    public boolean isDiscontinued() {
        return status == ProductStatus.DISCONTINUED;
    }

    private void requireActive() {
        if (isDiscontinued()) {
            throw new ProductDiscontinuedException(id);
        }
    }

    private static void requirePositive(Money price) {
        if (!price.isPositive()) {
            throw new InvalidProductException("the price must be greater than zero");
        }
    }
}
