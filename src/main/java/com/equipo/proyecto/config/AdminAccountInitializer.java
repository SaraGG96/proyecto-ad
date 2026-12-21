package com.equipo.proyecto.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.equipo.proyecto.model.Rol;
import com.equipo.proyecto.model.Usuario;
import com.equipo.proyecto.repository.UsuarioRepository;

@Component
@Profile("!prod")
public class AdminAccountInitializer implements ApplicationRunner {

    private static final String ADMIN_USERNAME = "admin";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminPassword;

    public AdminAccountInitializer(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.password}") String adminPassword) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        if (adminPassword.isBlank()) {
            throw new IllegalStateException("Configura ADMIN_PASSWORD para crear la cuenta de administración.");
        }

        usuarioRepository.findByNombreIgnoreCase(ADMIN_USERNAME).ifPresentOrElse(
                usuario -> {
                    if (usuario.getRol() != Rol.ADMIN) {
                        throw new IllegalStateException(
                                "El usuario 'admin' ya existe y no tiene el rol ADMIN.");
                    }
                },
                () -> usuarioRepository.save(new Usuario(
                        ADMIN_USERNAME,
                        passwordEncoder.encode(adminPassword),
                        Rol.ADMIN)));
    }
}
