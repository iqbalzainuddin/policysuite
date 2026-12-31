package com.iqbalmz.policysuite.policy.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PolicyResponse(
    UUID id,
    String holderName,
    String holderEmail,
    List<CoverageResponse> coverages,
    BigDecimal premium,
    String currency,
    LocalDate effectiveFrom,
    LocalDate effectiveTo,
    String status,
    Long version,
    Instant createdAt
) {
    public record CoverageResponse(
        String peril,
        BigDecimal limit,
        BigDecimal deductible,
        String currency
    ) {}
}
