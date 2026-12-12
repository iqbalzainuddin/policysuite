package com.iqbalmz.policysuite.policy.domain;

import java.util.Objects;

import com.iqbalmz.policysuite.common.money.Money;

public record Coverage(
    String peril,
    Money limit,
    Money deductible
) {
    public Coverage {
        Objects.requireNonNull(peril, "peril must not be null");
        
        peril = peril.trim();
        
        if (peril.isBlank()) {
            throw new IllegalArgumentException("peril must not be blank");
        }

        Objects.requireNonNull(limit, "limit must not be null");
        Objects.requireNonNull(deductible, "limit must not be null");

        if (!limit.currency().equals(deductible.currency())) {
            throw new IllegalArgumentException("limit and deductible currency must match");
        }

        if (deductible.amount().compareTo(limit.amount()) > 0) {
            throw new IllegalArgumentException("deductible must not be greater than limit");
        }
    }
}
