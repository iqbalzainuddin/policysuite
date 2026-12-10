package com.iqbalmz.policysuite.common.id;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class PolicyIdTest {
    @Test
    void of_acceptsUuid() {
        UUID uuid = UUID.randomUUID();
        PolicyId policyId = new PolicyId(uuid);

        assertThat(policyId.value()).isEqualTo(uuid);
    }

    @Test
    void from_parsesString() {
        UUID uuid = UUID.randomUUID();
        PolicyId policyId = PolicyId.from(uuid.toString());

        assertThat(policyId.value()).isEqualTo(uuid);
    }

    @Test
    void newId_generatesValue() {
        PolicyId policyId = PolicyId.newId();

        assertThat(policyId.value()).isNotNull();
    }

    @Test
    void constructor_rejectsNull() {
        assertThatThrownBy(() -> new PolicyId(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessageContaining("value");
    }
}
