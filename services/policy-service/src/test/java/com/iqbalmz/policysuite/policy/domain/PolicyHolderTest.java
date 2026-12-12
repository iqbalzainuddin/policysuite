package com.iqbalmz.policysuite.policy.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

public class PolicyHolderTest {
    @Test
    void createsHolder() {
        PolicyHolder holder = new PolicyHolder("Iqbal", "iqbal@example.com");

        assertThat(holder.fullName()).isEqualTo("Iqbal");
        assertThat(holder.email()).isEqualTo("iqbal@example.com");
    }

    @Test
    void trimsValue() {
        PolicyHolder holder = new PolicyHolder("  Iqbal  ", "  iqbal@example.com  ");

        assertThat(holder.fullName()).isEqualTo("Iqbal");
        assertThat(holder.email()).isEqualTo("iqbal@example.com");
    }

    @Test
    void rejectsBlankName() {
        assertThatThrownBy(() -> new PolicyHolder(" ", "iqbal@example.com"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("fullName");
    }

    @Test
    void rejectsBlankEmail() {
        assertThatThrownBy(() -> new PolicyHolder("Iqbal", " "))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("email");
    }
}
