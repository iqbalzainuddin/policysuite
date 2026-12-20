package com.iqbalmz.policysuite.policy.repo;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PolicyJpaRepository extends JpaRepository<PolicyJpaEntity, UUID> {
    
}
