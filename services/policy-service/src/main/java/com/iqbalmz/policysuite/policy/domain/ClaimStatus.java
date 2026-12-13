package com.iqbalmz.policysuite.policy.domain;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum ClaimStatus {
    FILED,
    IN_REVIEW,
    APPROVED,
    REJECTED,
    SETTLED;

    private static final Map<ClaimStatus, Set<ClaimStatus>> ALLOWED =
        Map.of(
            FILED, EnumSet.of(IN_REVIEW, REJECTED),
            IN_REVIEW, EnumSet.of(APPROVED, REJECTED),
            APPROVED, EnumSet.of(SETTLED),
            REJECTED, EnumSet.noneOf(ClaimStatus.class),
            SETTLED, EnumSet.noneOf(ClaimStatus.class)
        );

    public boolean canTransitionTo(ClaimStatus target) {
        return ALLOWED.getOrDefault(this, Set.of()).contains(target);
    }

    public ClaimStatus transitionTo(ClaimStatus target) {
        if (!canTransitionTo(target)) {
            throw new IllegalStateException(
                "Invalid claim status transition: "
                + this + " -> " + target
            );
        }

        return target;
    }
}
