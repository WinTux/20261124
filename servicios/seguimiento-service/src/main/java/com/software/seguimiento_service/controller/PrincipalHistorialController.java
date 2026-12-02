package com.software.seguimiento_service.controller;

import com.software.seguimiento_service.entity.PrincipalEventEntity;
import com.software.seguimiento_service.event.PrincipalStatusCambiado;
import com.software.seguimiento_service.service.PrincipalHistorialService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/seguimiento")
public class PrincipalHistorialController {
    private final PrincipalHistorialService principalHistorialService;
    public PrincipalHistorialController(PrincipalHistorialService principalHistorialService) {
        this.principalHistorialService = principalHistorialService;
    }
    @GetMapping("/historial/{principalId}")
    public List<PrincipalEventEntity> getHistorial(@PathVariable String principalId) {
        return principalHistorialService.findHistorial(principalId);
    }
}
