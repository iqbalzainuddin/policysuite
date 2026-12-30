package com.iqbalmz.policysuite.policy.repo;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface PolicyJpaRepository extends JpaRepository<PolicyJpaEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PolicyJpaEntity p where p.id = :id")
    Optional<PolicyJpaEntity> findByIdForUpdate(@Param("id") UUID id);

    @Query("""
        select p from PolicyJpaEntity p
        where p.createdAt >= :from and p.createdAt < :to
        order by p.createdAt desc, p.id desc
        """)
    List<PolicyJpaEntity> findFirstPage(
        @Param("from") Instant from,
        @Param("to") Instant to,
        Pageable pageable
    );

    @Query("""
        select p from PolicyJpaEntity p
        where p.createdAt >= :from and p.createdAt < :to
            and (p.createdAt < :afterCreatedAt
                or (p.createdAt = :afterCreatedAt
                    and p.id < :afterId))
        order by p.createdAt desc, p.id desc
        """)
    List<PolicyJpaEntity> findAfter(
        @Param("from") Instant from,
        @Param("to") Instant to,
        @Param("afterCreatedAt") Instant afterCreatedAt,
        @Param("afterId") UUID afterId,
        Pageable pageable
    );
}
