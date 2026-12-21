package com.equipo.proyecto.dto;

import com.equipo.proyecto.model.Rol;
import com.equipo.proyecto.model.Usuario;

public record UsuarioAdminView(Long id, String nombre, Rol rol) {

    public static UsuarioAdminView desde(Usuario usuario) {
        return new UsuarioAdminView(usuario.getId(), usuario.getNombre(), usuario.getRol());
    }
}
