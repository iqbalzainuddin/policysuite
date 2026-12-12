package com.iqbalmz.policysuite.policy.api;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreatePolicyRequest(
    @NotBlank String holderName,
    @NotNull @Positive BigDecimal premiumAmount,
    @NotBlank String currency
) {
    
}
