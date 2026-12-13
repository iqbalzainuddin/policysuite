package com.iqbalmz.policysuite.policy.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.iqbalmz.policysuite.common.id.ClaimId;
import com.iqbalmz.policysuite.common.id.PolicyId;
import com.iqbalmz.policysuite.common.money.Money;

public class ClaimTest {
    @Test
    void filesClaim() {
        Claim claim = Claim.file(
            ClaimId.newId(),
            PolicyId.newId(),
            new Money(new BigDecimal("900.00"), "USD"),
            LocalDate.of(2026, 6, 1)
        );

        assertThat(claim.status()).isEqualTo(ClaimStatus.FILED);
        assertThat(claim.amount().amount()).isEqualByComparingTo("900.00");
    }

    @Test
    void rejectsZeroAmount() {
        assertThatThrownBy(() -> Claim.file(
            ClaimId.newId(),
            PolicyId.newId(),
            new Money(new BigDecimal("0.00"), "USD"),
            LocalDate.of(2026, 6, 1)
        ))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("amount");
    }

    @Test
    void transitionsThroughLifecycle() {
        Claim claim = Claim.file(
            ClaimId.newId(),
            PolicyId.newId(),
            new Money(new BigDecimal("900.00"), "USD"),
            LocalDate.of(2026, 6, 1)
        );

        claim.transitionTo(ClaimStatus.IN_REVIEW);
        claim.transitionTo(ClaimStatus.APPROVED);
        claim.transitionTo(ClaimStatus.SETTLED);

        assertThat(claim.status()).isEqualTo(ClaimStatus.SETTLED);
    }

    @Test
    void rejectsInvalidTransition() {
        Claim claim = Claim.file(
            ClaimId.newId(),
            PolicyId.newId(),
            new Money(new BigDecimal("900.00"), "USD"),
            LocalDate.of(2026, 6, 1)
        );

        assertThatThrownBy(() -> claim.transitionTo(ClaimStatus.SETTLED))
            .isInstanceOf(IllegalStateException.class);
    }
}
