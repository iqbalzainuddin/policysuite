package com.iqbalmz.policysuite.policy.domain;

import java.util.Objects;

import com.iqbalmz.policysuite.common.id.PolicyId;
import com.iqbalmz.policysuite.common.money.Money;

public record Policy(
    PolicyId id, 
    String holderName, 
    Money premiumAmount
) {
    public Policy {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(holderName, "holderName must not be null");

        if (holderName.isBlank()) {
            throw new IllegalArgumentException("holderName must not be blank");
        }

        Objects.requireNonNull(premiumAmount, "premiumAmount must not be null");
    }
}
