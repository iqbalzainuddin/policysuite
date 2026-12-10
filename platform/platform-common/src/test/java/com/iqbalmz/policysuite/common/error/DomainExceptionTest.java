package com.iqbalmz.policysuite.common.error;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DomainExceptionTest {
    @Test
    void notFoundException_isDomainException() {
        NotFoundException ex = new NotFoundException("Policy not found");

        assertThat(ex).isInstanceOf(DomainException.class);
        assertThat(ex.getMessage()).isEqualTo("Policy not found");
    }

    @Test
    void conflictException_isDomainException() {
        ConflictException ex = new ConflictException("Version conflict");

        assertThat(ex).isInstanceOf(DomainException.class);
        assertThat(ex.getMessage()).isEqualTo("Version conflict");
    }
}
