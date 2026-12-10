package io.github.jasrodis.blueprint.product.domain;

import lombok.Value;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

/** An amount in an ISO 4217 currency with at most two decimals. */
@Value
@Accessors(fluent = true)
public class Money {

    BigDecimal amount;
    String currency;

    public Money(BigDecimal amount, String currency) {
        if (amount == null || amount.signum() < 0) {
            throw new InvalidProductException("amount must not be negative");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new InvalidProductException("amount must have at most two decimals");
        }
        try {
            this.currency = Currency.getInstance(currency == null ? "" : currency.toUpperCase()).getCurrencyCode();
        } catch (IllegalArgumentException e) {
            throw new InvalidProductException("currency must be an ISO 4217 code");
        }
        this.amount = amount.setScale(2, RoundingMode.UNNECESSARY);
    }

    public boolean isPositive() {
        return amount.signum() > 0;
    }

    @Override
    public String toString() {
        return amount.toPlainString() + " " + currency;
    }
}
