package com.software.seguimiento_service.consumer;

import tools.jackson.databind.ObjectMapper;
import com.software.seguimiento_service.event.PrincipalStatusCambiado;
import com.software.seguimiento_service.service.PrincipalHistorialService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PrincipalStatusConsumer {
    private static final Logger log = LoggerFactory.getLogger(PrincipalStatusConsumer.class);

    private final PrincipalHistorialService principalHistorialService;
    private final ObjectMapper objectMapper;

    public PrincipalStatusConsumer(PrincipalHistorialService principalHistorialService, ObjectMapper objectMapper) {
        this.principalHistorialService = principalHistorialService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "principal-status-events",
            containerFactory = "statusKafkaListenerContainerFactory"
    )
    public void consumir(String mensaje) throws Exception{
        log.info(
                "Mensaje recibido desde Kafka"
        );


            PrincipalStatusCambiado evento = objectMapper.readValue(mensaje, PrincipalStatusCambiado.class);
            principalHistorialService.registrar(evento);

            log.info(
                    "Evento principal-status procesado correctamente: eventoId={}, principalId={}, status={}, ubicacion={}, fechaSuceso={}",
                    evento.eventoId(),
                    evento.principalId(),
                    evento.status(),
                    evento.ubicacion(),
                    evento.fechaSuceso()
            );

    }
}
