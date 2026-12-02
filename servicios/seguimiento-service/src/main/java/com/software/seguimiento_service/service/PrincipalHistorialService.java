package com.software.seguimiento_service.service;

import com.software.seguimiento_service.entity.PrincipalEventEntity;
import com.software.seguimiento_service.event.PrincipalStatusCambiado;
import com.software.seguimiento_service.repository.PrincipalEventRepository;
import com.software.seguimiento_service.repository.PrincipalRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class PrincipalHistorialService {
    //private final ConcurrentHashMap<String, CopyOnWriteArrayList<PrincipalStatusCambiado>> historial =
    //        new ConcurrentHashMap<>();
    private final PrincipalRepository principalRepository;
    private final PrincipalEventRepository principalEventRepository;
    public PrincipalHistorialService(PrincipalRepository principalRepository, PrincipalEventRepository principalEventRepository) {
        this.principalRepository = principalRepository;
        this.principalEventRepository = principalEventRepository;
    }
    //private final ConcurrentHashMap<String, CopyOnWriteArrayList<PrincipalStatusCambiado>> historial = new ConcurrentHashMap<>();
    @Transactional
    public void registrar(PrincipalStatusCambiado evento){
        //historial.computeIfAbsent(evento.principalId(), id -> new CopyOnWriteArrayList<>()).add(evento);
        if(principalEventRepository.existsByEventoId(evento.eventoId())){
            return;
        }
        principalEventRepository.save(
                new PrincipalEventEntity(
                        evento.eventoId(),
                        evento.principalId(),
                        "PrincipalStatusCambiado",
                        evento.status(),
                        evento.ubicacion(),
                        evento.fechaSuceso()
                )
        );
        principalRepository.findById(evento.principalId())
                .ifPresent(principal ->
                        principal.actualizarStatus(
                                evento.status(),
                                evento.ubicacion()
                        )
                );
    }
    public List<PrincipalEventEntity> findHistorial(String principalId){
        //return List.copyOf(historial.getOrDefault(principalId, new CopyOnWriteArrayList<>()));
        return principalEventRepository.findByPrincipalIdOrderByFechaSucesoAsc(principalId);
    }
}
