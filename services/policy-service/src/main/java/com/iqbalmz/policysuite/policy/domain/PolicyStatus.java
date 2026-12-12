package com.iqbalmz.policysuite.policy.domain;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum PolicyStatus {
    DRAFT,
    QUOTED,
    BOUND,
    ACTIVE,
    RENEWED,
    CANCELLED,
    LAPSED,
    EXPIRED;

    private static final Map<PolicyStatus, Set<PolicyStatus>> ALLOWED =
        Map.of(
            DRAFT, EnumSet.of(QUOTED, CANCELLED),
            QUOTED, EnumSet.of(BOUND, CANCELLED),
            BOUND, EnumSet.of(ACTIVE, CANCELLED),
            ACTIVE, EnumSet.of(RENEWED, CANCELLED, LAPSED, EXPIRED),
            RENEWED, EnumSet.noneOf(PolicyStatus.class),
            CANCELLED, EnumSet.noneOf(PolicyStatus.class),
            LAPSED, EnumSet.noneOf(PolicyStatus.class),
            EXPIRED, EnumSet.noneOf(PolicyStatus.class)
        );

    public boolean canTransitionTo(PolicyStatus target) {
        return ALLOWED.getOrDefault(this, Set.of()).contains(target);
    }

    public PolicyStatus transitionTo(PolicyStatus target) {
        if (!canTransitionTo(target)) {
            throw new IllegalStateException(
                "Invalid policy status transition: "
                + this + " -> " + target
            );
        }
        return target;
    }
}
