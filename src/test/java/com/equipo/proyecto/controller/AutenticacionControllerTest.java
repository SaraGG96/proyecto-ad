package com.equipo.proyecto.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.transaction.annotation.Transactional;

import com.equipo.proyecto.model.Rol;
import com.equipo.proyecto.model.Usuario;
import com.equipo.proyecto.repository.UsuarioRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AutenticacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void limpiarUsuarios() {
        usuarioRepository.deleteAll();
    }

    @Test
    void muestraLaPaginaDeLoginSinAutenticacion() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Inicia sesión")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Portal de personal")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("action=\"/login\"")));
    }

    @Test
    void muestraElPortalDePersonalSinAutenticacion() throws Exception {
        mockMvc.perform(get("/personal"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Portal de personal")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Estará disponible próximamente")));
    }

    @Test
    void registraClienteGuardandoLaContrasenaEncriptada() throws Exception {
        mockMvc.perform(post("/registro")
                        .with(csrf())
                        .param("nombre", "clienteNuevo")
                        .param("contrasena", "panaderia123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/?registrado"));

        Usuario cliente = usuarioRepository.findByNombreIgnoreCase("clienteNuevo").orElseThrow();
        assertThat(cliente.getRol()).isEqualTo(Rol.USER);
        assertThat(cliente.getPassword()).isNotEqualTo("panaderia123");
        assertThat(passwordEncoder.matches("panaderia123", cliente.getPassword())).isTrue();
    }

    @Test
    void noPermiteRegistrarUnNombreYaUtilizado() throws Exception {
        usuarioRepository.save(new Usuario("cliente", passwordEncoder.encode("panaderia123"), Rol.USER));

        mockMvc.perform(post("/registro")
                        .with(csrf())
                        .param("nombre", "CLIENTE")
                        .param("contrasena", "panaderia456"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("ya está registrado")));
    }

    @Test
    void iniciaSesionYAbreElPortalDelCliente() throws Exception {
        usuarioRepository.save(new Usuario("cliente", passwordEncoder.encode("panaderia123"), Rol.USER));

        MvcResult resultado = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "CLIENTE")
                        .param("password", "panaderia123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cliente"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) resultado.getRequest().getSession(false);
        mockMvc.perform(get("/cliente").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("<span>cliente</span>")));
    }

    @Test
    void rechazaCredencialesIncorrectas() throws Exception {
        usuarioRepository.save(new Usuario("cliente", passwordEncoder.encode("panaderia123"), Rol.USER));

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "cliente")
                        .param("password", "incorrecta"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/?error"));
    }
}
