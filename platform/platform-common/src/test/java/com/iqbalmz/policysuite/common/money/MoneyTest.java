package com.iqbalmz.policysuite.common.money;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class MoneyTest {
    @Test
    void of_normalizesScaleAndCurrency() {
        Money money = Money.of("10", "usd");

        assertThat(money.amount()).isEqualByComparingTo("10.00");
        assertThat(money.currency()).isEqualTo("USD");
    }

    @Test
    void add_sameCurrency_returnsSum() {
        Money result = Money.of("10.00", "USD").add(Money.of("2.50", "USD"));

        assertThat(result.amount()).isEqualByComparingTo("12.50");
        assertThat(result.currency()).isEqualTo("USD");
    }

    @Test
    void add_differentCurrency_throwsException() {
        Money usd = Money.of("10.00", "USD");
        Money eur = Money.of("2.50", "EUR");

        assertThatThrownBy(() -> usd.add(eur))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("currency mismatch");
    }

    @Test
    void constructor_rejectsNullAmount() {
        assertThatThrownBy(() -> new Money(null, "USD"))
            .isInstanceOf(NullPointerException.class)
            .hasMessageContaining("amount");
    }
}
