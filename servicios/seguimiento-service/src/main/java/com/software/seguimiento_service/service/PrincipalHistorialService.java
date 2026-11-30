package com.software.seguimiento_service.service;

import com.software.seguimiento_service.event.PrincipalStatusCambiado;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class PrincipalHistorialService {
    private final ConcurrentHashMap<String, CopyOnWriteArrayList<PrincipalStatusCambiado>> historial =
            new ConcurrentHashMap<>();
    public void registrar(PrincipalStatusCambiado evento){
        historial.computeIfAbsent(evento.principalId(), id -> new CopyOnWriteArrayList<>()).add(evento);
    }
    public List<PrincipalStatusCambiado> findHistorial(String principalId){
        return List.copyOf(historial.getOrDefault(principalId, new CopyOnWriteArrayList<>()));
    }
}
