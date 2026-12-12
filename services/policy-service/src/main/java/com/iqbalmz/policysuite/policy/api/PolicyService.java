package com.iqbalmz.policysuite.policy.api;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.iqbalmz.policysuite.common.error.NotFoundException;
import com.iqbalmz.policysuite.common.id.PolicyId;
import com.iqbalmz.policysuite.common.money.Money;
import com.iqbalmz.policysuite.policy.domain.Policy;
import com.iqbalmz.policysuite.policy.repo.PolicyRepository;

@Service
public class PolicyService {
    private final PolicyRepository policyRepository;

    public PolicyService(PolicyRepository policyRepository) {
        this.policyRepository= policyRepository;
    }

    private PolicyResponse toResponse(Policy policy) {
        return new PolicyResponse(
            policy.id().value(),
            policy.holderName(),
            policy.premiumAmount().amount(),
            policy.premiumAmount().currency()
        );
    }

    public PolicyResponse create(CreatePolicyRequest request) {
        Policy policy = new Policy(
            PolicyId.newId(),
            request.holderName().trim(), 
            new Money(request.premiumAmount(), request.currency().trim())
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
