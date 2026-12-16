package com.equipo.proyecto.service;

public class NombreUsuarioDuplicadoException extends RuntimeException {
    public NombreUsuarioDuplicadoException(String nombre) {
        super("El nombre de usuario \"" + nombre + "\" ya está registrado.");
    }
}
