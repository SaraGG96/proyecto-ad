package com.equipo.proyecto.service;

import java.util.List;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.equipo.proyecto.model.Reserva;
import com.equipo.proyecto.model.Rol;
import com.equipo.proyecto.model.Usuario;
import com.equipo.proyecto.repository.ReservaRepository;
import com.equipo.proyecto.repository.UsuarioRepository;

@Service
public class AdministracionUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ReservaRepository reservaRepository;
    private final PasswordEncoder passwordEncoder;

    public AdministracionUsuarioService(
            UsuarioRepository usuarioRepository,
            ReservaRepository reservaRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.reservaRepository = reservaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe el usuario con ID " + id));
    }

    @Transactional
    public Usuario actualizar(Long id, String nombre, Rol rol, String nuevaContrasena) {
        Usuario usuario = buscarPorId(id);
        String nombreNormalizado = nombre.trim();

        if (usuarioRepository.existsByNombreIgnoreCaseAndIdNot(nombreNormalizado, id)) {
            throw new NombreUsuarioDuplicadoException(nombreNormalizado);
        }
        if (usuario.getRol() == Rol.ADMIN && rol != Rol.ADMIN && usuarioRepository.countByRol(Rol.ADMIN) <= 1) {
            throw new UltimoAdministradorException();
        }

        String contrasenaHash = nuevaContrasena == null || nuevaContrasena.isBlank()
                ? null
                : passwordEncoder.encode(nuevaContrasena);
        usuario.actualizarDatos(nombreNormalizado, rol, contrasenaHash);
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = buscarPorId(id);
        if (usuario.getRol() == Rol.ADMIN && usuarioRepository.countByRol(Rol.ADMIN) <= 1) {
            throw new UltimoAdministradorException();
        }

        List<Reserva> reservas = reservaRepository.findByUsuarioIdOrderByFechaCreacionDesc(id);
        reservaRepository.deleteAll(reservas);
        usuarioRepository.delete(usuario);
    }
}
