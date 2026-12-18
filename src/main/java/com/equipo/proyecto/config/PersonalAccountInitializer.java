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
public class PersonalAccountInitializer implements ApplicationRunner {

    private static final String PERSONAL_USERNAME = "personal";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String personalPassword;

    public PersonalAccountInitializer(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.personal.password}") String personalPassword) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.personalPassword = personalPassword;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        if (personalPassword.isBlank()) {
            throw new IllegalStateException("Configura PERSONAL_PASSWORD para crear la cuenta de personal.");
        }

        usuarioRepository.findByNombreIgnoreCase(PERSONAL_USERNAME).ifPresentOrElse(
                usuario -> {
                    if (usuario.getRol() != Rol.PERSONAL) {
                        throw new IllegalStateException(
                                "El usuario 'personal' ya existe y no tiene el rol PERSONAL.");
                    }
                },
                () -> usuarioRepository.save(new Usuario(
                        PERSONAL_USERNAME,
                        passwordEncoder.encode(personalPassword),
                        Rol.PERSONAL)));
    }
}
