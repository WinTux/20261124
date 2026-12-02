package com.software.seguimiento_service.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "principal_event",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_principal_event_id",
                        columnNames = "evento_id")
        }
)
public class PrincipalEventEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "evento_id", nullable = false, unique = true)
    private UUID eventoId;
    private String principalId;
    private String tipoEvento;
    private String status;
    private String ubicacion;
    private Instant fechaSuceso;
    protected PrincipalEventEntity() {}
    public PrincipalEventEntity(UUID eventoId, String principalId, String tipoEvento, String status, String ubicacion, Instant fechaSuceso) {
        this.eventoId = eventoId;
        this.principalId = principalId;
        this.tipoEvento = tipoEvento;
        this.status = status;
        this.ubicacion = ubicacion;
        this.fechaSuceso = fechaSuceso;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getEventoId() {
        return eventoId;
    }

    public void setEventoId(UUID eventoId) {
        this.eventoId = eventoId;
    }

    public String getPrincipalId() {
        return principalId;
    }

    public void setPrincipalId(String principalId) {
        this.principalId = principalId;
    }

    public String getTipoEvento() {
        return tipoEvento;
    }

    public void setTipoEvento(String tipoEvento) {
        this.tipoEvento = tipoEvento;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public Instant getFechaSuceso() {
        return fechaSuceso;
    }

    public void setFechaSuceso(Instant fechaSuceso) {
        this.fechaSuceso = fechaSuceso;
    }
}
