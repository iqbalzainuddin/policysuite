package com.iqbalmz.policysuite.policy.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record UpdatePolicyRequest(
    @NotNull @PositiveOrZero Long expectedVersion,
    @NotBlank String holderName,
    @NotBlank String holderEmail,
    @NotEmpty List<CreatePolicyRequest.@Valid CoverageRequest> coverages,
    @NotNull @Positive BigDecimal premium,
    @NotBlank String currency,
    @NotNull LocalDate effectiveFrom,
    @NotNull LocalDate effectiveTo
) {
    
}
