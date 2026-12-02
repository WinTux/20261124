package com.software.seguimiento_service.repository;

import com.software.seguimiento_service.entity.PrincipalEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrincipalRepository extends JpaRepository<PrincipalEntity, String> {
}
