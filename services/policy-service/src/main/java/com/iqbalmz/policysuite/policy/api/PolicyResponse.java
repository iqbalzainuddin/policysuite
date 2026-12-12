package com.iqbalmz.policysuite.policy.api;

import java.math.BigDecimal;
import java.util.UUID;

public record PolicyResponse(
    UUID id,
    String holderName,
    BigDecimal premiumAmount,
    String currency
) {
    
}
