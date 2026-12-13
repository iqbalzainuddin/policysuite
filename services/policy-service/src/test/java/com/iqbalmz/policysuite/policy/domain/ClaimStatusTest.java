package com.iqbalmz.policysuite.policy.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

public class ClaimStatusTest {
    @Test
    void allowsFiledToInReviewOrRejected() {
        assertThat(ClaimStatus.FILED.canTransitionTo(ClaimStatus.IN_REVIEW)).isTrue();
        assertThat(ClaimStatus.FILED.canTransitionTo(ClaimStatus.REJECTED)).isTrue();
    }

    @Test
    void allowsReviewToApprovedOrRejected() {
        assertThat(ClaimStatus.IN_REVIEW.canTransitionTo(ClaimStatus.APPROVED)).isTrue();
        assertThat(ClaimStatus.IN_REVIEW.canTransitionTo(ClaimStatus.REJECTED)).isTrue();
    }

    @Test
    void allowsApprovedToSettled() {
        assertThat(ClaimStatus.APPROVED.canTransitionTo(ClaimStatus.SETTLED)).isTrue();
    }

    @Test
    void rejectsInvalidTransitions() {
        assertThat(ClaimStatus.SETTLED.canTransitionTo(ClaimStatus.IN_REVIEW)).isFalse();
        assertThat(ClaimStatus.REJECTED.canTransitionTo(ClaimStatus.APPROVED)).isFalse();
    }

    @Test
    void transitionTo_throwsOnInvalid() {
        assertThatThrownBy(() -> ClaimStatus.SETTLED.transitionTo(ClaimStatus.IN_REVIEW))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("SETTLED")
            .hasMessageContaining("IN_REVIEW");
    }
}
