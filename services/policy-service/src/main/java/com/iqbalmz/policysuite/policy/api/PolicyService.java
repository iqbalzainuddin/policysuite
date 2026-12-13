package com.iqbalmz.policysuite.policy.api;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.iqbalmz.policysuite.common.error.NotFoundException;
import com.iqbalmz.policysuite.common.id.PolicyId;
import com.iqbalmz.policysuite.common.money.Money;
import com.iqbalmz.policysuite.policy.domain.Coverage;
import com.iqbalmz.policysuite.policy.domain.Policy;
import com.iqbalmz.policysuite.policy.domain.PolicyHolder;
import com.iqbalmz.policysuite.policy.repo.PolicyRepository;

@Service
public class PolicyService {
    private final PolicyRepository policyRepository;

    public PolicyService(PolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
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
        
        policyRepository.save(policy);

        return toResponse(policy);
    }

    public PolicyResponse get(UUID id) {
        PolicyId policyId = PolicyId.of(id);
        Policy policy = policyRepository.findById(policyId)
            .orElseThrow(() -> new NotFoundException("Policy not found: " + id));
        return toResponse(policy);
    }
}
