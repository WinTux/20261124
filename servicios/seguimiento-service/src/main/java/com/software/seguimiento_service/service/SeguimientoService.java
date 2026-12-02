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
        PrincipalEntity principal = new PrincipalEntity(
                principalReceived.principalId(),
                principalReceived.sender(),
                principalReceived.recipient(),
                principalReceived.origen(),
                principalReceived.destino(),
                "RECIBIDO",
                principalReceived.origen()
        );
        principalRepository.save(principal);
        principalEventRepository.save(
                new PrincipalEventEntity(
                        principalReceived.eventoId(),
                        principalReceived.principalId(),
                        "PrincipalRecibido",
                        "RECIBIDO",
                        principalReceived.origen(),
                        principalReceived.timestamp()
                )
        );
    }

    public PrincipalEntity findById(String principalId) {
        log.info("Buscando PrincipalReceived con principalId: {}", principalId);
        //return Optional.ofNullable(principalReceivedMap.get(principalId));
        return principalRepository.findById(principalId).orElse(null);
    }
}
