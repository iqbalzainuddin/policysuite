package com.iqbalmz.policysuite.policy.domain;

import java.util.Objects;

public record PolicyHolder(String fullName, String email) {
    public PolicyHolder {
        Objects.requireNonNull(fullName, "fullName must not be null");
        Objects.requireNonNull(email, "email must not be null");

        fullName = fullName.trim();
        email = email.trim();

        if (fullName.isBlank()) {
            throw new IllegalArgumentException("fullName must not be blank");
        }

        if (email.isBlank()) {
            throw new IllegalArgumentException("email must not be blank");
        }
    }
}
