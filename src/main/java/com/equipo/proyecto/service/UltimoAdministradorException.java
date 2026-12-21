package com.equipo.proyecto.service;

public class UltimoAdministradorException extends RuntimeException {

    public UltimoAdministradorException() {
        super("No se puede eliminar ni degradar la última cuenta administradora.");
    }
}
