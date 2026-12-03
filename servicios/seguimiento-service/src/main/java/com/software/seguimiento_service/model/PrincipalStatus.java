package com.software.seguimiento_service.model;

public enum PrincipalStatus {
    RECIBIDO,
    CLASIFICADO,
    EN_TRANSITO,
    ENVIADO;
    public boolean puedeCambiarA(PrincipalStatus siguiente) {
        return switch (this){
            case RECIBIDO -> siguiente == CLASIFICADO;
            case CLASIFICADO -> siguiente == EN_TRANSITO;
            case EN_TRANSITO -> siguiente == ENVIADO;
            default -> false;
        };
    }
}
