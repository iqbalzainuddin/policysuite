package com.iqbalmz.policysuite.common.id;

import java.util.Objects;
import java.util.UUID;

public record PolicyId(UUID value) {
    public PolicyId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public static PolicyId of(UUID value) {
        return new PolicyId(value);
    }

    public static PolicyId newId() {
        return new PolicyId(UUID.randomUUID());
    }

    public static PolicyId from(String value) {
        return new PolicyId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
