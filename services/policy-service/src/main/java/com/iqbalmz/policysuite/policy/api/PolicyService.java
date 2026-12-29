package com.iqbalmz.policysuite.policy.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iqbalmz.policysuite.common.error.ConflictException;
import com.iqbalmz.policysuite.common.error.NotFoundException;
import com.iqbalmz.policysuite.common.id.PolicyId;
import com.iqbalmz.policysuite.common.money.Money;
import com.iqbalmz.policysuite.policy.domain.Coverage;
import com.iqbalmz.policysuite.policy.domain.Policy;
import com.iqbalmz.policysuite.policy.domain.PolicyHolder;
import com.iqbalmz.policysuite.policy.repo.PolicyCoverageJpaEntity;
import com.iqbalmz.policysuite.policy.repo.PolicyJpaEntity;
import com.iqbalmz.policysuite.policy.repo.PolicyJpaRepository;
import com.iqbalmz.policysuite.policy.repo.PolicyPersistenceMapper;

@Service
public class PolicyService {
    private final PolicyJpaRepository policyJpaRepository;

    public PolicyService(PolicyJpaRepository policyJpaRepository) {
        this.policyJpaRepository = policyJpaRepository;
    }

    private PolicyResponse toResponse(Policy policy, Long version) {
        return new PolicyResponse(
            policy.id().value(),
            policy.holder().fullName(),
            policy.holder().email(),
            policy.coverages().stream()
                .map(coverage -> new PolicyResponse.CoverageResponse(
                    coverage.peril(),
                    coverage.limit().amount(),
                    coverage.deductible().amount(),
                    coverage.limit().currency()
                ))
                .toList(),
            policy.premium().amount(),
            policy.premium().currency(),
            policy.effectiveFrom(),
            policy.effectiveTo(),
            policy.status().name(),
            version
        );
    }

    private Policy buildDomainPolicy(
        UUID id,
        String holderName,
        String holderEmail,
        List<CreatePolicyRequest.CoverageRequest> coverageRequests,
        BigDecimal premium,
        String currency,
        LocalDate effectiveFrom,
        LocalDate effectiveTo
    ) {
        return Policy.createDraft(
            PolicyId.of(id),
            new PolicyHolder(holderName, holderEmail),
            coverageRequests.stream()
                .map(coverage -> new Coverage(
                    coverage.peril(),
                    new Money(coverage.limit(), currency),
                    new Money(coverage.deductible(), currency)
                ))
                .toList(),
            new Money(premium, currency),
            effectiveFrom,
            effectiveTo
        );
    }

    @Transactional(readOnly = true)
    public List<PolicyResponse> list(int offset, int limit) {
        PageRequest page = PageRequest.of(
            offset / limit,
            limit,
            Sort.by(Sort.Direction.DESC, PolicyJpaEntity::getCreatedAt)
                .and(Sort.by(Sort.Direction.DESC, PolicyJpaEntity::getId))
        );

        return policyJpaRepository.findAll(page).stream()
            .map(entity -> toResponse(
                PolicyPersistenceMapper.toDomain(entity),
                entity.getVersion()
            ))
            .toList();
    }

    @Transactional
    public PolicyResponse create(CreatePolicyRequest request) {
        Policy policy = buildDomainPolicy(
            PolicyId.newId().value(),
            request.holderName(),
            request.holderEmail(),
            request.coverages(),
            request.premium(),
            request.currency(),
            request.effectiveFrom(),
            request.effectiveTo()    
        );
        
        PolicyJpaEntity entity = PolicyPersistenceMapper.toEntity(policy);
        PolicyJpaEntity saved =  policyJpaRepository.saveAndFlush(entity);

        return toResponse(policy, saved.getVersion());
    }

    @Transactional(readOnly = true)
    public PolicyResponse get(UUID id) {
        PolicyJpaEntity policy = policyJpaRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Policy not found: " + id));
        
        return toResponse(
            PolicyPersistenceMapper.toDomain(policy),
            policy.getVersion()
        );
    }

    @Transactional
    public PolicyResponse update(UUID id, UpdatePolicyRequest request) {
        Policy validated = buildDomainPolicy(
            id,
            request.holderName(),
            request.holderEmail(),
            request.coverages(),
            request.premium(),
            request.currency(),
            request.effectiveFrom(),
            request.effectiveTo()    
        );

        PolicyJpaEntity policy = policyJpaRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Policy not found: " + id));

        Long currentVersion = policy.getVersion();
        if (!Objects.equals(currentVersion, request.expectedVersion())) {
            throw new ConflictException(
                "Stale policy version: expected "
                + request.expectedVersion()
                + ", current "
                + currentVersion
            );
        }

        policy.setHolderName(validated.holder().fullName());
        policy.setHolderEmail(validated.holder().email());
        policy.setPremiumAmount(validated.premium().amount());
        policy.setPremiumCurrency(validated.premium().currency());
        policy.setEffectiveFrom(validated.effectiveFrom());
        policy.setEffectiveTo(validated.effectiveTo());
        policy.setUpdatedAt(Instant.now());

        policy.getCoverages().clear();
        Instant now = Instant.now();
        for (Coverage coverage : validated.coverages()) {
            policy.addCoverage(new PolicyCoverageJpaEntity(
                UUID.randomUUID(),
                coverage.peril(),
                coverage.limit().amount(),
                coverage.deductible().amount(),
                coverage.limit().currency(),
                now,
                now
            ));
        }

        try {
            PolicyJpaEntity saved = policyJpaRepository.saveAndFlush(policy);
            return toResponse(PolicyPersistenceMapper.toDomain(saved), saved.getVersion());
        } catch (ObjectOptimisticLockingFailureException ex) {
            throw new ConflictException(
                "Policy was updated by another request; reload and retry"
            );
        }
    }
}
