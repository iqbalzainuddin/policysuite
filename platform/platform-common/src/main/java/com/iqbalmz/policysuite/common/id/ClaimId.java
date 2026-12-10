package com.iqbalmz.policysuite.common.id;

import java.util.Objects;
import java.util.UUID;

public record ClaimId(UUID value) {
    public ClaimId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public static ClaimId of(UUID value) {
        return new ClaimId(value);
    }

    public static ClaimId newId() {
        return new ClaimId(UUID.randomUUID());
    }

    public static ClaimId from(String value) {
        return new ClaimId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}