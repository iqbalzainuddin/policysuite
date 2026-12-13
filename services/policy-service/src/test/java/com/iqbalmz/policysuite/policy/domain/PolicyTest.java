package com.iqbalmz.policysuite.policy.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.iqbalmz.policysuite.common.id.PolicyId;
import com.iqbalmz.policysuite.common.money.Money;

public class PolicyTest {
    private final PolicyHolder holder = new PolicyHolder(
        "Iqbal",
        "iqbal@example.com"
    );
    private final Coverage collision = new Coverage(
        "COLLISION",
        new Money(new BigDecimal("10000.00"), "USD"),
        new Money(new BigDecimal("500.00"), "USD")
    );

    @Test
    void createsDraftPolicy() {
        Policy policy = Policy.createDraft(
            PolicyId.newId(),
            holder,
            List.of(collision),
            new Money(new BigDecimal("120.00"), "USD"),
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 12, 31)
        );

        assertThat(policy.status()).isEqualTo(PolicyStatus.DRAFT);
        assertThat(policy.holder().fullName()).isEqualTo("Iqbal");
        assertThat(policy.coverages()).hasSize(1);
        assertThat(policy.premium().amount()).isEqualByComparingTo("120.00");
    }

    @Test
    void rejectsEmptyCoverages() {
        assertThatThrownBy(() -> Policy.createDraft(
            PolicyId.newId(),
            holder,
            List.of(),
            new Money(new BigDecimal("120.00"), "USD"),
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 12, 31)
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("coverage");
    }

    @Test
    void rejectsInvalidEffectivePeriod() {
        assertThatThrownBy(() -> Policy.createDraft(
            PolicyId.newId(),
            holder,
            List.of(collision),
            new Money(new BigDecimal("120.00"), "USD"),
            LocalDate.of(2026, 12, 31),
            LocalDate.of(2026, 1, 1)
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("effective");
    }

    @Test
    void rejectsPremiumCurrencyMismatch() {
        Coverage eurCoverage = new Coverage(
            "THEFT",
            new Money(new BigDecimal("10000.00"), "EUR"),
            new Money(new BigDecimal("500.00"), "EUR")
        );

        assertThatThrownBy(() -> Policy.createDraft(
            PolicyId.newId(),
            holder,
            List.of(eurCoverage),
            new Money(new BigDecimal("120.00"), "USD"),
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 12, 31)
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("currency");
    }

    @Test
    void transitionsStatusUsingStateMachine() {
        Policy policy = Policy.createDraft(
            PolicyId.newId(),
            holder,
            List.of(collision),
            new Money(new BigDecimal("120.00"), "USD"),
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 12, 31)
        );

        policy.transitionTo(PolicyStatus.QUOTED);

        assertThat(policy.status()).isEqualTo(PolicyStatus.QUOTED);
    }

    @Test
    void rejectsInvalidTransition() {
        Policy policy = Policy.createDraft(
            PolicyId.newId(),
            holder,
            List.of(collision),
            new Money(new BigDecimal("120.00"), "USD"),
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 12, 31)
        );

        assertThatThrownBy(() -> policy.transitionTo(PolicyStatus.ACTIVE))
            .isInstanceOf(IllegalStateException.class);
    }
}
