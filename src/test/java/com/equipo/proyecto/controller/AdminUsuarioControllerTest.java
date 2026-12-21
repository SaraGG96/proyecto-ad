package com.equipo.proyecto.controller;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.equipo.proyecto.dto.ReservaProductoForm;
import com.equipo.proyecto.model.Producto;
import com.equipo.proyecto.model.Reserva;
import com.equipo.proyecto.model.Rol;
import com.equipo.proyecto.model.Usuario;
import com.equipo.proyecto.repository.ProductoRepository;
import com.equipo.proyecto.repository.ReservaRepository;
import com.equipo.proyecto.repository.UsuarioRepository;
import com.equipo.proyecto.service.ReservaService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminUsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void soloElAdminPuedeVerTodosLosUsuariosYNoSeMuestranLasContrasenas() throws Exception {
        Usuario cliente = usuarioRepository.save(new Usuario(
                "usuarioListado", passwordEncoder.encode("cliente123"), Rol.USER));

        mockMvc.perform(get("/admin/usuarios").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("usuarioListado")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("personal")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString(cliente.getPassword()))));

        mockMvc.perform(get("/admin/usuarios").with(user("personal").roles("PERSONAL")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/usuarios").with(user("cliente").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminPuedeEditarNombreRolYContrasenaOpcional() throws Exception {
        Usuario usuario = usuarioRepository.save(new Usuario(
                "usuarioEditar", passwordEncoder.encode("original123"), Rol.USER));

        mockMvc.perform(post("/admin/usuarios/{id}/editar", usuario.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("nombre", "empleadoEditado")
                        .param("rol", "PERSONAL")
                        .param("contrasena", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/usuarios?actualizado"));

        Usuario editado = usuarioRepository.findById(usuario.getId()).orElseThrow();
        assertThat(editado.getNombre()).isEqualTo("empleadoEditado");
        assertThat(editado.getRol()).isEqualTo(Rol.PERSONAL);
        assertThat(passwordEncoder.matches("original123", editado.getPassword())).isTrue();

        mockMvc.perform(post("/admin/usuarios/{id}/editar", usuario.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("nombre", "empleadoEditado")
                        .param("rol", "PERSONAL")
                        .param("contrasena", "nuevaClave123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/usuarios?actualizado"));

        Usuario conNuevaContrasena = usuarioRepository.findById(usuario.getId()).orElseThrow();
        assertThat(passwordEncoder.matches("nuevaClave123", conNuevaContrasena.getPassword())).isTrue();
    }

    @Test
    void impideEliminarODegradarAlUltimoAdmin() throws Exception {
        Usuario admin = usuarioRepository.findByNombreIgnoreCase("admin").orElseThrow();

        mockMvc.perform(post("/admin/usuarios/{id}/editar", admin.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("nombre", "admin")
                        .param("rol", "PERSONAL")
                        .param("contrasena", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "No se puede eliminar ni degradar la última cuenta administradora.")));
        assertThat(usuarioRepository.findById(admin.getId()).orElseThrow().getRol()).isEqualTo(Rol.ADMIN);

        mockMvc.perform(post("/admin/usuarios/{id}/eliminar", admin.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/usuarios?ultimoAdmin"));
        assertThat(usuarioRepository.findById(admin.getId())).isPresent();
    }

    @Test
    void eliminarUsuarioTambienEliminaSusReservasPeroPersonalNoPuedeHacerlo() throws Exception {
        Usuario cliente = usuarioRepository.save(new Usuario(
                "clienteBorrable", passwordEncoder.encode("cliente123"), Rol.USER));
        Producto producto = productoRepository.findAll().get(0);
        Reserva reserva = reservaService.crear(
                cliente, List.of(new ReservaProductoForm(producto.getId(), 2)));

        mockMvc.perform(post("/admin/usuarios/{id}/eliminar", cliente.getId())
                        .with(user("personal").roles("PERSONAL"))
                        .with(csrf()))
                .andExpect(status().isForbidden());
        assertThat(usuarioRepository.findById(cliente.getId())).isPresent();
        assertThat(reservaRepository.findById(reserva.getId())).isPresent();

        mockMvc.perform(post("/admin/usuarios/{id}/eliminar", cliente.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/usuarios?eliminado"));

        assertThat(usuarioRepository.findById(cliente.getId())).isEmpty();
        assertThat(reservaRepository.findById(reserva.getId())).isEmpty();
    }
}
