package io.github.jasrodis.blueprint.product.infrastructure.persistence.hibernate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

/** Persistence representation of a product, for the command side. Converted by {@link JpaProductMapper}. */
@Entity(name = "product")
@Table(name = "product")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JpaProduct {

    @Id
    UUID id;
    String sku;
    String name;
    @Column(name = "price_amount")
    BigDecimal priceAmount;
    @Column(name = "price_currency")
    String priceCurrency;
    String status;
    /** Optimistic lock: a concurrent change of the same product fails instead of overwriting. */
    @Version
    Long version;
}
