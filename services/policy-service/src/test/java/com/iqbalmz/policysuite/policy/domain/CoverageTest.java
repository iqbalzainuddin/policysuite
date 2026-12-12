package com.iqbalmz.policysuite.policy.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.iqbalmz.policysuite.common.money.Money;

public class CoverageTest {
    @Test
    void createsCoverage() {
        Coverage coverage = new Coverage(
            "COLLISION",
            new Money(new BigDecimal("10000.00"), "USD"),
            new Money(new BigDecimal("500.00"), "USD")
        );

        assertThat(coverage.peril()).isEqualTo("COLLISION");
        assertThat(coverage.limit().amount()).isEqualByComparingTo("10000.00");
        assertThat(coverage.deductible().amount()).isEqualByComparingTo("500.00");
    }

    @Test
    void rejectsDeductibleGreaterThanLimit() {
        assertThatThrownBy(() -> new Coverage(
            "COLLISION",
            new Money(new BigDecimal("500.00"), "USD"),
            new Money(new BigDecimal("1000.00"), "USD")
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("deductible");
    }

    @Test
    void rejectsCurrencyMismatch() {
        assertThatThrownBy(() -> new Coverage(
            "COLLISION",
            new Money(new BigDecimal("1000.00"), "USD"),
            new Money(new BigDecimal("100.00"), "EUR")
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("currency");
    }

    @Test
    void rejectsBlankPeril() {
        assertThatThrownBy(() -> new Coverage(
            " ",
            new Money(new BigDecimal("1000.00"), "USD"),
            new Money(new BigDecimal("100.00"), "USD")
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("peril");
    }
}
