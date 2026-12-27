package com.iqbalmz.policysuite.policy.repo;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface PolicyJpaRepository extends JpaRepository<PolicyJpaEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PolicyJpaEntity p where p.id = :id")
    Optional<PolicyJpaEntity> findByIdForUpdate(@Param("id") UUID id);
}
