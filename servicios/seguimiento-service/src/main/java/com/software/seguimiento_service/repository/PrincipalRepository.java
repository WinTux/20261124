package com.software.seguimiento_service.repository;

import com.software.seguimiento_service.entity.PrincipalEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PrincipalRepository extends JpaRepository<PrincipalEntity, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
         SELECT p FROM PrincipalEntity p WHERE p.principalId = :principalId
    """)
    Optional<PrincipalEntity> findByPrincipalIdForUpdate(@Param("principalId") String principalId);
}
