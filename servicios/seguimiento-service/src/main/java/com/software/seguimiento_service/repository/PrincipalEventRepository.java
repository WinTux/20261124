package com.software.seguimiento_service.repository;

import com.software.seguimiento_service.entity.PrincipalEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PrincipalEventRepository extends JpaRepository<PrincipalEventEntity, Long> {
    boolean existsByEventoId(UUID eventoId);
    List<PrincipalEventEntity> findByPrincipalIdOrderByFechaSucesoAsc(String principalId);
}
