package com.pepito.principal_service.producer;

import com.pepito.principal_service.event.PrincipalStatusCambiado;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class PrincipalStatusProducer {
    private final KafkaTemplate<String, PrincipalStatusCambiado> kafkaTemplate;
    public PrincipalStatusProducer(KafkaTemplate<String, PrincipalStatusCambiado> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }
    public CompletableFuture<SendResult<String, PrincipalStatusCambiado>> publish(PrincipalStatusCambiado evento) {
        return kafkaTemplate.send("principal-status-events",evento.principalId(),evento);
    }
}
