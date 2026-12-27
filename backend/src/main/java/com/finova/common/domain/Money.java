package com.finova.common.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Immutable monetary value object enforcing exact decimal arithmetic (SCALE = 4, HALF_UP)
 * and matching currency checks for all Finova accounting calculations.
 */
public record Money(BigDecimal amount, String currencyCode) {

    public static final int SCALE = 4;
    public static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    public Money {
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(currencyCode, "currencyCode must not be null");
        String normalizedCode = currencyCode.trim().toUpperCase();
        if (normalizedCode.length() != 3) {
            throw new IllegalArgumentException("currencyCode must be a 3-letter ISO code: " + currencyCode);
        }
        amount = amount.setScale(SCALE, ROUNDING);
        currencyCode = normalizedCode;
    }

    public static Money of(BigDecimal amount, String currencyCode) {
        return new Money(amount, currencyCode);
    }

    public static Money of(String amount, String currencyCode) {
        return new Money(new BigDecimal(amount), currencyCode);
    }

    public static Money zero(String currencyCode) {
        return new Money(BigDecimal.ZERO, currencyCode);
    }

    public Money add(Money other) {
        assertSameCurrency(other);
        return new Money(this.amount.add(other.amount), this.currencyCode);
    }

    public Money subtract(Money other) {
        assertSameCurrency(other);
        return new Money(this.amount.subtract(other.amount), this.currencyCode);
    }

    public Money multiply(BigDecimal factor) {
        Objects.requireNonNull(factor, "factor must not be null");
        return new Money(this.amount.multiply(factor), this.currencyCode);
    }

    public Money negate() {
        return new Money(this.amount.negate(), this.currencyCode);
    }

    public boolean isZero() {
        return this.amount.compareTo(BigDecimal.ZERO) == 0;
    }

    public boolean isPositive() {
        return this.amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isNegative() {
        return this.amount.compareTo(BigDecimal.ZERO) < 0;
    }

    private void assertSameCurrency(Money other) {
        Objects.requireNonNull(other, "other must not be null");
        if (!this.currencyCode.equals(other.currencyCode)) {
            throw new IllegalArgumentException(
                "Currency mismatch: cannot combine " + this.currencyCode + " and " + other.currencyCode
            );
        }
    }
}