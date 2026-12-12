package com.iqbalmz.policysuite.policy.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

public class PolicyStatusTest {
    @Test
    void allowsDraftToQuoted() {
        assertThat(PolicyStatus.DRAFT.canTransitionTo(PolicyStatus.QUOTED)).isTrue();
    }

    @Test
    void allowsQuotedToBound() {
        assertThat(PolicyStatus.QUOTED.canTransitionTo(PolicyStatus.BOUND)).isTrue();
    }

    @Test
    void allowsBoundToActive() {
        assertThat(PolicyStatus.BOUND.canTransitionTo(PolicyStatus.ACTIVE)).isTrue();
    }

    @Test
    void allowsActiveToRenewedCancelledLapsedExpired() {
        assertThat(PolicyStatus.ACTIVE.canTransitionTo(PolicyStatus.RENEWED)).isTrue();
        assertThat(PolicyStatus.ACTIVE.canTransitionTo(PolicyStatus.CANCELLED)).isTrue();
        assertThat(PolicyStatus.ACTIVE.canTransitionTo(PolicyStatus.LAPSED)).isTrue();
        assertThat(PolicyStatus.ACTIVE.canTransitionTo(PolicyStatus.EXPIRED)).isTrue();
    }

    @Test
    void allowsEarlyCancellation() {
        assertThat(PolicyStatus.DRAFT.canTransitionTo(PolicyStatus.CANCELLED)).isTrue();
        assertThat(PolicyStatus.QUOTED.canTransitionTo(PolicyStatus.CANCELLED)).isTrue();
        assertThat(PolicyStatus.BOUND.canTransitionTo(PolicyStatus.CANCELLED)).isTrue();
    }

    @Test
    void rejectsInvalidJump() {
        assertThat(PolicyStatus.DRAFT.canTransitionTo(PolicyStatus.ACTIVE)).isFalse();
        assertThat(PolicyStatus.CANCELLED.canTransitionTo(PolicyStatus.ACTIVE)).isFalse();
        assertThat(PolicyStatus.EXPIRED.canTransitionTo(PolicyStatus.ACTIVE)).isFalse();
    }

    @Test
    void transitionTo_returnsTargetWhenAllowed() {
        assertThat(PolicyStatus.DRAFT.transitionTo(PolicyStatus.QUOTED)).isEqualTo(PolicyStatus.QUOTED);
    }

    @Test
    void transitionTo_throwsWhenInvalid() {
        assertThatThrownBy(() -> PolicyStatus.DRAFT.transitionTo(PolicyStatus.ACTIVE))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("DRAFT")
            .hasMessageContaining("ACTIVE");
    }
}
