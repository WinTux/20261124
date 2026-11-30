package com.pepito.principal_service.controller;

import com.pepito.principal_service.dto.PrincipalReceivedRequest;
import com.pepito.principal_service.dto.PrincipalStatusRequest;
import com.pepito.principal_service.event.PrincipalReceived;
import com.pepito.principal_service.event.PrincipalStatusCambiado;
import com.pepito.principal_service.producer.PrincipalEventProducer;
import com.pepito.principal_service.producer.PrincipalStatusProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/principales")
public class PrincipalController {
    private final PrincipalEventProducer producer;
    private final PrincipalStatusProducer statusProducer;
    private static final Set<String> STATUS_VALIDOS = Set.of(
            "CLASIFICADO",
            "EN_TRANSITO",
            "ENVIADO"
    );
    public PrincipalController(PrincipalEventProducer producer, PrincipalStatusProducer statusProducer) {
        this.producer = producer;
        this.statusProducer = statusProducer;
    }
    @PostMapping("/receive")
    public ResponseEntity<PrincipalReceived> receive(@RequestBody PrincipalReceivedRequest request) {
        PrincipalReceived evento = new PrincipalReceived(
                UUID.randomUUID(),
                request.principalId(),
                request.sender(),
                request.recipient(),
                request.origen(),
                request.destino(),
                Instant.now()
        );
        producer.publish(evento);
        return ResponseEntity.accepted().body(evento);
    }
    @PostMapping("/{productoId}/status")
    public ResponseEntity<?> actualizarStatus(@PathVariable String productoId, @RequestBody PrincipalStatusRequest request) {
        if(request.status() == null || !STATUS_VALIDOS.contains(request.status())) {
            return ResponseEntity.badRequest().body("El status debe ser CLASIFICADO, EN_TRANSITO o ENVIADO");
        }
        if(request.ubicacion() == null || request.ubicacion().isBlank()) {
            return ResponseEntity.badRequest().body("La ubicacion es obligatoria");
        }
        PrincipalStatusCambiado evento = new PrincipalStatusCambiado(
                UUID.randomUUID(),
                productoId,
                request.status(),
                request.ubicacion(),
                Instant.now()
        );
        statusProducer.publish(evento);
        return ResponseEntity.accepted().body(evento);
    }
}
