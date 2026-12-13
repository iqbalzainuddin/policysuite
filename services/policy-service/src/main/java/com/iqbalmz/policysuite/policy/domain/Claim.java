package com.iqbalmz.policysuite.policy.domain;

import java.time.LocalDate;
import java.util.Objects;

import com.iqbalmz.policysuite.common.id.ClaimId;
import com.iqbalmz.policysuite.common.id.PolicyId;
import com.iqbalmz.policysuite.common.money.Money;

public class Claim {
    private final ClaimId id;
    private final PolicyId policyId;
    private final Money amount;
    private final LocalDate lossDate;
    private ClaimStatus status;

    private Claim(
        ClaimId id,
        PolicyId policyId,
        Money amount,
        LocalDate lossDate,
        ClaimStatus status
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.policyId = Objects.requireNonNull(policyId, "policyId must not be null");
        this.amount = Objects.requireNonNull(amount, "amount must not be null");
        this.lossDate = Objects.requireNonNull(lossDate, "lossDate must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");

        if (amount.amount().signum() <= 0) {
            throw new IllegalArgumentException("claim amount must be greater than zero");
        }
    }

    public static Claim file(
        ClaimId id,
        PolicyId policyId,
        Money amount,
        LocalDate lossDate
    ) {
        return new Claim(id, policyId, amount, lossDate, ClaimStatus.FILED);
    }

    public void transitionTo(ClaimStatus target) {
        this.status = this.status.transitionTo(target);
    }

    public ClaimId id() {
        return id;
    }

    public PolicyId policyId() {
        return policyId;
    }

    public Money amount() {
        return amount;
    }

    public LocalDate lossDate() {
        return lossDate;
    }

    public ClaimStatus status() {
        return status;
    }
}
