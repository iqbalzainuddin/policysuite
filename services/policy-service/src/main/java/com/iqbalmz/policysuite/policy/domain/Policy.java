package com.iqbalmz.policysuite.policy.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import com.iqbalmz.policysuite.common.id.PolicyId;
import com.iqbalmz.policysuite.common.money.Money;

public class Policy {
    private final PolicyId id;
    private final PolicyHolder holder;
    private final List<Coverage> coverages;
    private final Money premium;
    private final LocalDate effectiveFrom;
    private final LocalDate effectiveTo;
    private PolicyStatus status;

    private Policy(
        PolicyId id,
        PolicyHolder holder,
        List<Coverage> coverages,
        Money premium,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        PolicyStatus status
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.holder = Objects.requireNonNull(holder, "holder must not be null");
        this.coverages = Objects.requireNonNull(coverages, "coverages must not be null");
        this.premium = Objects.requireNonNull(premium, "premium must not be null");
        this.effectiveFrom = Objects.requireNonNull(effectiveFrom, "effectiveFrom must not be null");
        this.effectiveTo = Objects.requireNonNull(effectiveTo, "effectiveTo must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");

        if (this.coverages.isEmpty()) {
            throw new IllegalArgumentException("at least one coverage is required");
        }

        if (this.effectiveFrom.isAfter(this.effectiveTo)) {
            throw new IllegalArgumentException("effectiveFrom must not be after effectiveTo");
        }

        for (Coverage coverage : this.coverages) {
            if (!coverage.limit().currency().equals(this.premium.currency())) {
                throw new IllegalArgumentException("coverage and premium currency must match");
            }
        }
    }

    public static Policy createDraft(
        PolicyId id,
        PolicyHolder holder,
        List<Coverage> coverages,
        Money premium,
        LocalDate effectiveFrom,
        LocalDate effectiveTo
    ) {
        return new Policy(
            id,
            holder,
            coverages,
            premium,
            effectiveFrom,
            effectiveTo,
            PolicyStatus.DRAFT
        );
    }

    public void transitionTo(PolicyStatus target) {
        this.status = this.status.transitionTo(target);
    }

    public PolicyId id() {
        return id;
    }

    public PolicyHolder holder() {
        return holder;
    }

    public List<Coverage> coverages() {
        return coverages;
    }

    public Money premium() {
        return premium;
    }

    public LocalDate effectiveFrom() {
        return effectiveFrom;
    }

    public LocalDate effectiveTo() {
        return effectiveTo;
    }

    public PolicyStatus status() {
        return status;
    }
}
