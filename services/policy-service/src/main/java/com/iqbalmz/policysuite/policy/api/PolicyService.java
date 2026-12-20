package com.iqbalmz.policysuite.policy.api;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iqbalmz.policysuite.common.error.NotFoundException;
import com.iqbalmz.policysuite.common.id.PolicyId;
import com.iqbalmz.policysuite.common.money.Money;
import com.iqbalmz.policysuite.policy.domain.Coverage;
import com.iqbalmz.policysuite.policy.domain.Policy;
import com.iqbalmz.policysuite.policy.domain.PolicyHolder;
import com.iqbalmz.policysuite.policy.repo.PolicyJpaRepository;
import com.iqbalmz.policysuite.policy.repo.PolicyPersistenceMapper;

@Service
public class PolicyService {
    private final PolicyJpaRepository policyJpaRepository;

    public PolicyService(PolicyJpaRepository policyJpaRepository) {
        this.policyJpaRepository = policyJpaRepository;
    }

    private PolicyResponse toResponse(Policy policy) {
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
            policy.status().name()
        );
    }

    @Transactional
    public PolicyResponse create(CreatePolicyRequest request) {
        String currency = request.currency().trim();

        Policy policy = Policy.createDraft(
            PolicyId.newId(),
            new PolicyHolder(request.holderName(), request.holderEmail()),
            request.coverages().stream()
                .map(coverage -> new Coverage(
                    coverage.peril(),
                    new Money(coverage.limit(), currency),
                    new Money(coverage.deductible(), currency)
                ))
                .toList(),
            new Money(request.premium(), currency),
            request.effectiveFrom(),
            request.effectiveTo()
        );
        
        policyJpaRepository.save(PolicyPersistenceMapper.toEntity(policy));

        return toResponse(policy);
    }

    @Transactional(readOnly = true)
    public PolicyResponse get(UUID id) {
        Policy policy = policyJpaRepository.findById(id)
            .map(PolicyPersistenceMapper::toDomain)
            .orElseThrow(() -> new NotFoundException("Policy not found: " + id));
        return toResponse(policy);
    }
}
