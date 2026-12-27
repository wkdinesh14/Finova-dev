package com.finova.common.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void roundsToFourDecimalPlacesHalfUp() {
        Money value = Money.of("100.12345", "lkr");
        assertThat(value.amount()).isEqualByComparingTo("100.1235");
        assertThat(value.currencyCode()).isEqualTo("LKR");
    }

    @Test
    void addsAndSubtractsMatchingCurrencies() {
        Money a = Money.of("1500.25", "LKR");
        Money b = Money.of("499.75", "LKR");

        assertThat(a.add(b).amount()).isEqualByComparingTo("2000.0000");
        assertThat(a.subtract(b).amount()).isEqualByComparingTo("1000.5000");
    }

    @Test
    void multipliesByTaxOrExchangeRate() {
        Money base = Money.of("1000.00", "LKR");
        Money vat = base.multiply(new BigDecimal("0.18"));
        assertThat(vat.amount()).isEqualByComparingTo("180.0000");
    }

    @Test
    void rejectsCurrencyMismatch() {
        Money lkr = Money.of("100.00", "LKR");
        Money usd = Money.of("100.00", "USD");

        assertThatThrownBy(() -> lkr.add(usd))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Currency mismatch");
    }
}