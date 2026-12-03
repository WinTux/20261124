package com.software.seguimiento_service.service;

public class PaqueteNotFoundException extends RuntimeException{
    public PaqueteNotFoundException(String productoId) {
        super("Paquete no encontrado para el producto con ID: " + productoId + ".");
    }
}
