package com.iqbalmz.policysuite.common.id;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class ClaimIdTest {
    @Test
    void of_acceptsUuid() {
        UUID uuid = UUID.randomUUID();
        ClaimId claimId = new ClaimId(uuid);

        assertThat(claimId.value()).isEqualTo(uuid);
    }

    @Test
    void from_parsesString() {
        UUID uuid = UUID.randomUUID();
        ClaimId claimId = ClaimId.from(uuid.toString());

        assertThat(claimId.value()).isEqualTo(uuid);
    }

    @Test
    void newId_generatesValue() {
        ClaimId claimId = ClaimId.newId();

        assertThat(claimId.value()).isNotNull();
    }

    @Test
    void constructor_rejectsNull() {
        assertThatThrownBy(() -> new ClaimId(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessageContaining("value");
    }
}
