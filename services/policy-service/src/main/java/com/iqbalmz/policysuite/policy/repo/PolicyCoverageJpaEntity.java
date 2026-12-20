package com.iqbalmz.policysuite.policy.repo;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "policy_coverage")
public class PolicyCoverageJpaEntity {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_id", nullable = false)
    private PolicyJpaEntity policy;

    @Column(nullable = false, length = 100)
    private String peril;

    @Column(name = "limit_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal limitAmount;

    @Column(name = "deductible_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal deductibleAmount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected PolicyCoverageJpaEntity() {
        // For JPA
    }

    public PolicyCoverageJpaEntity(
        UUID id,
        String peril,
        BigDecimal limitAmount,
        BigDecimal deductibleAmount,
        String currency,
        Instant createdAt,
        Instant updatedAt
    ) {
        this.id = id;
        this.peril = peril;
        this.limitAmount = limitAmount;
        this.deductibleAmount = deductibleAmount;
        this.currency = currency;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    void setPolicy(PolicyJpaEntity policy) {
        this.policy = policy;
    }

    public UUID getId() { 
        return id; 
    }

    public String getPeril() { 
        return peril; 
    }

    public BigDecimal getLimitAmount() { 
        return limitAmount; 
    }

    public BigDecimal getDeductibleAmount() { 
        return deductibleAmount; 
    }

    public String getCurrency() { 
        return currency; 
    }

    public Instant getCreatedAt() { 
        return createdAt; 
    }

    public Instant getUpdatedAt() { 
        return updatedAt; 
    }
}
