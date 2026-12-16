package com.equipo.proyecto.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.equipo.proyecto.model.Rol;
import com.equipo.proyecto.model.Usuario;
import com.equipo.proyecto.repository.UsuarioRepository;

@Service
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario registrarCliente(String nombre, String contrasena) {
        String nombreNormalizado = nombre.trim();
        if (usuarioRepository.existsByNombreIgnoreCase(nombreNormalizado)) {
            throw new NombreUsuarioDuplicadoException(nombreNormalizado);
        }

        String contrasenaEncriptada = passwordEncoder.encode(contrasena);
        Usuario cliente = new Usuario(nombreNormalizado, contrasenaEncriptada, Rol.USER);
        return usuarioRepository.save(cliente);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String nombre) throws UsernameNotFoundException {
        return usuarioRepository.findByNombreIgnoreCase(nombre.trim())
                .orElseThrow(() -> new UsernameNotFoundException("No se encontró el usuario."));
    }
}
