package com.equipo.proyecto.model;

public enum EstadoReserva {
    PENDIENTE("Pendiente"),
    COMPLETADA("Completada"),
    RECHAZADA("Rechazada"),
    CANCELADA("Cancelada");

    private final String etiqueta;

    EstadoReserva(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
