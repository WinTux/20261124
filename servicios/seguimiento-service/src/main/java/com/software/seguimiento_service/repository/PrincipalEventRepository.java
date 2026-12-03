package com.software.seguimiento_service.repository;

import com.software.seguimiento_service.entity.PrincipalEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface PrincipalEventRepository extends JpaRepository<PrincipalEventEntity, Long> {
    boolean existsByEventoId(UUID eventoId);
    List<PrincipalEventEntity> findByPrincipalIdOrderByFechaSucesoAsc(String principalId);
    @Modifying
    @Query(value = """
        INSERT INTO principal_event (
            evento_id,
            principal_id,
            tipo_evento,
            status,
            ubicacion,
            fecha_suceso
        )
        VALUES (
            :eventoId,
            :principalId,
            :tipoEvento,
            :status,
            :ubicacion,
            :fechaSuceso
        )
        ON CONFLICT (evento_id) DO NOTHING
    """, nativeQuery = true)
    int insertIfAbsent(
            @Param("eventoId") UUID eventoId,
            @Param("principalId") String principalId,
            @Param("tipoEvento") String tipoEvento,
            @Param("status") String status,
            @Param("ubicacion") String ubicacion,
            @Param("fechaSuceso") Instant fechaSuceso
    );
}
