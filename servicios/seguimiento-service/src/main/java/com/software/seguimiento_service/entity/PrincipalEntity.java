package com.software.seguimiento_service.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "principal")
public class PrincipalEntity {
    @Id
    private String principalId;
    private String sender;
    private String recipient;
    private String origen;
    private String destino;
    private String estadoActual;
    private String ubicacionActual;
    protected PrincipalEntity() {}
    public PrincipalEntity(String principalId, String sender, String recipient, String origen, String destino, String estadoActual, String ubicacionActual) {
        this.principalId = principalId;
        this.sender = sender;
        this.recipient = recipient;
        this.origen = origen;
        this.destino = destino;
        this.estadoActual = estadoActual;
        this.ubicacionActual = ubicacionActual;
    }

    public String getPrincipalId() {
        return principalId;
    }

    public void setPrincipalId(String principalId) {
        this.principalId = principalId;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        this.destino = destino;
    }

    public String getEstadoActual() {
        return estadoActual;
    }

    public void setEstadoActual(String estadoActual) {
        this.estadoActual = estadoActual;
    }

    public String getUbicacionActual() {
        return ubicacionActual;
    }

    public void setUbicacionActual(String ubicacionActual) {
        this.ubicacionActual = ubicacionActual;
    }
    public void actualizarStatus(String estado, String ubicacion){
        this.estadoActual = estado;
        this.ubicacionActual = ubicacion;
    }
}
