package com.iqbalmz.policysuite.policy.repo;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "policy")
public class PolicyJpaEntity {
    @Id
    private UUID id;

    @Column(name = "holder_name", nullable = false, length = 200)
    private String holderName;

    @Column(name = "holder_email", nullable = false, length = 200)
    private String holderEmail;

    @Column(name = "premium_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal premiumAmount;

    @Column(name = "premium_currency", nullable = false, length = 3)
    private String premiumCurrency;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to", nullable = false)
    private LocalDate effectiveTo;

    @Column(nullable = false, length = 30)
    private String status;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "policy", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PolicyCoverageJpaEntity> coverages = new ArrayList<>();

    protected PolicyJpaEntity() {
        // For JPA
    }

    public PolicyJpaEntity(
        UUID id,
        String holderName,
        String holderEmail,
        BigDecimal premiumAmount,
        String premiumCurrency,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        String status,
        Instant createdAt,
        Instant updatedAt
    ) {
        this.id = id;
        this.holderName = holderName;
        this.holderEmail = holderEmail;
        this.premiumAmount = premiumAmount;
        this.premiumCurrency = premiumCurrency;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public void addCoverage(PolicyCoverageJpaEntity coverage) {
        coverage.setPolicy(this);
        this.coverages.add(coverage);
    }

    public UUID getId() { 
        return id; 
    }

    public String getHolderName() { 
        return holderName; 
    }

    public String getHolderEmail() { 
        return holderEmail; 
    }

    public BigDecimal getPremiumAmount() { 
        return premiumAmount; 
    }

    public String getPremiumCurrency() { 
        return premiumCurrency; 
    }

    public LocalDate getEffectiveFrom() { 
        return effectiveFrom; 
    }

    public LocalDate getEffectiveTo() { 
        return effectiveTo; 
    }

    public String getStatus() { 
        return status; 
    }

    public Long getVersion() {
        return version;
    }

    public Instant getCreatedAt() { 
        return createdAt; 
    }

    public Instant getUpdatedAt() { 
        return updatedAt; 
    }

    public List<PolicyCoverageJpaEntity> getCoverages() { 
        return coverages; 
    }

    public void setHolderName(String holderName) {
        this.holderName = holderName;
    }

    public void setHolderEmail(String holderEmail) {
        this.holderEmail = holderEmail;
    }

    public void setPremiumAmount(BigDecimal premiumAmount) {
        this.premiumAmount = premiumAmount;
    }

    public void setPremiumCurrency(String premiumCurrency) {
        this.premiumCurrency = premiumCurrency;
    }

    public void setEffectiveFrom(LocalDate effectiveFrom) {
        this.effectiveFrom = effectiveFrom;
    }

    public void setEffectiveTo(LocalDate effectiveTo) {
        this.effectiveTo = effectiveTo;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
