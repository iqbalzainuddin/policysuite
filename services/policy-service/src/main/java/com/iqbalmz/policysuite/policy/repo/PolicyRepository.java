package com.iqbalmz.policysuite.policy.repo;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Repository;

import com.iqbalmz.policysuite.common.id.PolicyId;
import com.iqbalmz.policysuite.policy.domain.Policy;

@Repository
public class PolicyRepository {
    private final ConcurrentMap<PolicyId, Policy> store = new ConcurrentHashMap<>();

    public Policy save(Policy policy) {
        store.put(policy.id(), policy);
        return policy;
    }

    public Optional<Policy> findById(PolicyId policyId) {
        return Optional.ofNullable(store.get(policyId));
    }
}
