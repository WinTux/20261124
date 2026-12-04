package com.software.seguimiento_service.service;

import com.software.seguimiento_service.entity.PrincipalEntity;
import com.software.seguimiento_service.entity.PrincipalEventEntity;
import com.software.seguimiento_service.event.PrincipalReceived;
import com.software.seguimiento_service.repository.PrincipalEventRepository;
import com.software.seguimiento_service.repository.PrincipalRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SeguimientoService {

    private static final Logger log = LoggerFactory.getLogger(SeguimientoService.class);

    //private final Map<String, PrincipalReceived> principalReceivedMap = new ConcurrentHashMap<>();
    private final PrincipalRepository principalRepository;
    private final PrincipalEventRepository principalEventRepository;
    public SeguimientoService(PrincipalRepository principalRepository, PrincipalEventRepository principalEventRepository) {
        this.principalRepository = principalRepository;
        this.principalEventRepository = principalEventRepository;
    }
    @Transactional
    public void register(PrincipalReceived principalReceived) {
        log.info("Registrando PrincipalReceived con principalId: {}", principalReceived.principalId());
        log.info("Origen: {}", principalReceived.origen());
        log.info("Destino: {}", principalReceived.destino());

        //principalReceivedMap.put(principalReceived.principalId(), principalReceived);
        int insertado = principalEventRepository.insertIfAbsent(
                principalReceived.eventoId(),
                principalReceived.principalId(),
                "PrincipalRecibido",
                "RECIBIDO",
                principalReceived.origen(),
                principalReceived.timestamp()
        );
        if (insertado == 0) {// Si es 0 entonces ya estaba registrado, ahora no se hace nada.
            return;
        }

        PrincipalEntity principal = new PrincipalEntity(
                principalReceived.principalId(),
                principalReceived.sender(),
                principalReceived.recipient(),
                principalReceived.origen(),
                principalReceived.destino(),
                "RECIBIDO",
                principalReceived.origen()
        );
        PrincipalEntity principalGuardado = principalRepository.save(principal);
        log.info("PrincipalEntity guardado correctamente con principalId: {}, estadoActual: {}, ubicacionActual: {}",
                principalGuardado.getPrincipalId(),
                principalGuardado.getEstadoActual(),
                principalGuardado.getUbicacionActual());
/*
        PrincipalEventEntity eventoGuardado = principalEventRepository.save(
                new PrincipalEventEntity(
                        principalReceived.eventoId(),
                        principalReceived.principalId(),
                        "PrincipalRecibido",
                        "RECIBIDO",
                        principalReceived.origen(),
                        principalReceived.timestamp()
                )
        );
        log.info("PrincipalEventEntity guardado correctamente con id: {}, eventoId: {}, principalId: {}, tipoEvento: {}",
                eventoGuardado.getId(),
                eventoGuardado.getEventoId(),
                eventoGuardado.getPrincipalId(),
                eventoGuardado.getTipoEvento());*/
    }

    public PrincipalEntity findById(String principalId) {
        log.info("Buscando PrincipalReceived con principalId: {}", principalId);
        //return Optional.ofNullable(principalReceivedMap.get(principalId));
        PrincipalEntity principal = principalRepository.findById(principalId).orElse(null);

        if (principal == null) {
            log.warn("No se encontró PrincipalEntity con principalId: {}", principalId);
        } else {
            log.info("PrincipalEntity encontrado con principalId: {}, estadoActual: {}, ubicacionActual: {}",
                    principal.getPrincipalId(),
                    principal.getEstadoActual(),
                    principal.getUbicacionActual());
        }

        return principal;
    }
}
