package com.pepito.principal_service.event;

import java.time.Instant;
import java.util.UUID;

public record PrincipalStatusCambiado (
        UUID eventoId,
        String principalId,
        String status,
        String ubicacion,
        Instant fechaSuceso
){
}
