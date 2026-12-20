package com.iqbalmz.policysuite.policy.repo;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.iqbalmz.policysuite.common.id.PolicyId;
import com.iqbalmz.policysuite.common.money.Money;
import com.iqbalmz.policysuite.policy.domain.Coverage;
import com.iqbalmz.policysuite.policy.domain.Policy;
import com.iqbalmz.policysuite.policy.domain.PolicyHolder;
import com.iqbalmz.policysuite.policy.domain.PolicyStatus;

public final class PolicyPersistenceMapper {
    private PolicyPersistenceMapper() {}

    public static PolicyJpaEntity toEntity(Policy policy) {
        Instant now = Instant.now();
        PolicyJpaEntity entity = new PolicyJpaEntity(
            policy.id().value(),
            policy.holder().fullName(),
            policy.holder().email(),
            policy.premium().amount(),
            policy.premium().currency(),
            policy.effectiveFrom(),
            policy.effectiveTo(),
            policy.status().name(),
            now,
            now
        );

        for (Coverage coverage : policy.coverages()) {
            entity.addCoverage(new PolicyCoverageJpaEntity(
                UUID.randomUUID(),
                coverage.peril(),
                coverage.limit().amount(),
                coverage.deductible().amount(),
                coverage.limit().currency(),
                now,
                now
            ));
        }

        return entity;
    }

    public static Policy toDomain(PolicyJpaEntity entity) {
        List<Coverage> coverages = entity.getCoverages().stream()
            .map(coverage -> new Coverage(
                coverage.getPeril(),
                new Money(coverage.getLimitAmount(), coverage.getCurrency()),
                new Money(coverage.getDeductibleAmount(), coverage.getCurrency())
            ))
            .toList();
        
        Policy policy = Policy.createDraft(
            PolicyId.of(entity.getId()),
            new PolicyHolder(entity.getHolderName(), entity.getHolderEmail()),
            coverages,
            new Money(entity.getPremiumAmount(), entity.getPremiumCurrency()),
            entity.getEffectiveFrom(),
            entity.getEffectiveTo()
        );

        PolicyStatus target = PolicyStatus.valueOf(entity.getStatus());

        if (policy.status() != target) {
            if (target != PolicyStatus.DRAFT) {
                throw new IllegalStateException("Unsupported persisted status in day 3: " + target);
            }
        }

        return policy;
    }
}
