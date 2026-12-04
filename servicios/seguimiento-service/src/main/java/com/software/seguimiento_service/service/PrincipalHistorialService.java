package com.software.seguimiento_service.service;

import com.software.seguimiento_service.entity.PrincipalEntity;
import com.software.seguimiento_service.entity.PrincipalEventEntity;
import com.software.seguimiento_service.event.PrincipalStatusCambiado;
import com.software.seguimiento_service.model.PrincipalStatus;
import com.software.seguimiento_service.repository.PrincipalEventRepository;
import com.software.seguimiento_service.repository.PrincipalRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.attribute.UserPrincipalNotFoundException;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class PrincipalHistorialService {
    private static final Logger log = LoggerFactory.getLogger(PrincipalHistorialService.class);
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
    public void registrar(PrincipalStatusCambiado evento) throws Exception{
        log.info("Registrando evento de cambio de estado. eventoId={}, principalId={}, status={}, ubicacion={}",
                evento.eventoId(), evento.principalId(), evento.status(), evento.ubicacion());
        //historial.computeIfAbsent(evento.principalId(), id -> new CopyOnWriteArrayList<>()).add(evento);
        PrincipalEntity principal = principalRepository
                .findByPrincipalIdForUpdate(evento.principalId())
                .orElseThrow(() -> {
                    log.warn("Principal no encontrado para registrar evento. principalId={}, eventoId={}",evento.principalId(), evento.eventoId());
                    return new PaqueteNotFoundException(evento.principalId());
                });
        if (principalEventRepository.existsByEventoId(evento.eventoId())) {
            log.info("Evento duplicado ignorado. eventoId={}, principalId={}", evento.eventoId(), evento.principalId());
            return;
        }

        /*PrincipalEntity principal = principalRepository.findByPrincipalIdForUpdate(evento.principalId())
                .orElseThrow(() -> {
                    log.warn("Principal no encontrado para registrar evento. principalId={}, eventoId={}",
                            evento.principalId(), evento.eventoId());
                    return new UserPrincipalNotFoundException(evento.principalId());
                });*/
        log.debug("Principal encontrado con bloqueo para actualización. principalId={}, estadoActual={}",
                evento.principalId(), principal.getEstadoActual());
        PrincipalStatus estadoActual =
                PrincipalStatus.valueOf(principal.getEstadoActual());
        PrincipalStatus estadoNuevo;
        try {
            estadoNuevo = PrincipalStatus.valueOf(evento.status());
        } catch (IllegalArgumentException e) {
            log.warn("Estado desconocido recibido. principalId={}, eventoId={}, status={}",
                    evento.principalId(), evento.eventoId(), evento.status());
            throw new PrincipalCambioIvalidoException("Estado desconosido: " + evento.status());
        }
        if (!estadoActual.puedeCambiarA(estadoNuevo)) {
            log.warn("Transición de estado no permitida. principalId={}, eventoId={}, estadoActual={}, estadoNuevo={}",
                    evento.principalId(), evento.eventoId(), estadoActual, estadoNuevo);
            throw new PrincipalCambioIvalidoException("Transición no permitida desde " + estadoActual + " a " + estadoNuevo + ".");
        }
        // Insertando el evento de manera atómica
        int insertado = principalEventRepository.insertIfAbsent(
                evento.eventoId(),
                evento.principalId(),
                "PrincipalStatusCambiado",
                evento.status(),
                evento.ubicacion(),
                evento.fechaSuceso()
        );
        if (insertado == 0){
            return;
        }

        PrincipalStatus statusActual =
                PrincipalStatus.valueOf(principal.getEstadoActual());
        PrincipalStatus statusNuevo;
        try{
            statusNuevo = PrincipalStatus.valueOf(evento.status());
        }catch(IllegalArgumentException e){
            log.error("Estado desconocido: " + evento.status());
            throw  new PrincipalCambioIvalidoException("Estado desconocido: " + evento.status());
        }
        if(!statusActual.puedeCambiarA(statusNuevo)){
            log.error("Transición no permitida: " + statusActual + " -> " + statusNuevo);
            throw new PrincipalCambioIvalidoException("Transición no permitida: " + statusActual + " -> " + statusNuevo);
        }
        principal.actualizarStatus(evento.status(), evento.ubicacion());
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
        log.info("Evento de cambio de estado guardado. eventoId={}, principalId={}, estadoNuevo={}",
                evento.eventoId(), evento.principalId(), evento.status());
        principal.actualizarStatus(evento.status(), evento.ubicacion());
        log.info("Estado del principal actualizado. principalId={}, estadoActual={}, ubicacionActual={}",
                evento.principalId(), evento.status(), evento.ubicacion());
        /*principalRepository.findById(evento.principalId())
                .ifPresent(principal ->
                        principal.actualizarStatus(
                                evento.status(),
                                evento.ubicacion()
                        )
                );*/
    }
    public List<PrincipalEventEntity> findHistorial(String principalId){
        log.info("Consultando historial del principal. principalId={}", principalId);
        //return List.copyOf(historial.getOrDefault(principalId, new CopyOnWriteArrayList<>()));
        List<PrincipalEventEntity> historial = principalEventRepository.findByPrincipalIdOrderByFechaSucesoAsc(principalId);
        log.info("Historial consultado. principalId={}, totalEventos={}", principalId, historial.size());
        return historial;
    }
}
