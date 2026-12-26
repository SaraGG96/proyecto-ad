package com.equipo.proyecto.controller;

import java.util.List;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.equipo.proyecto.model.Producto;
import com.equipo.proyecto.model.EstadoReserva;
import com.equipo.proyecto.model.Reserva;
import com.equipo.proyecto.model.Rol;
import com.equipo.proyecto.model.Usuario;
import com.equipo.proyecto.repository.ProductoRepository;
import com.equipo.proyecto.repository.ReservaRepository;
import com.equipo.proyecto.repository.UsuarioRepository;
import com.equipo.proyecto.service.ReservaService;
import com.equipo.proyecto.dto.ReservaProductoForm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReservaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ReservaService reservaService;

    @Test
    void guardaLaReservaYLaMuestraCuandoElClienteVuelveAIniciarSesion() throws Exception {
        Usuario cliente = usuarioRepository.save(new Usuario(
                "clienteReservas", passwordEncoder.encode("panaderia123"), Rol.USER));
        List<Producto> productos = productoRepository.findAll();
        assertThat(productos).isNotEmpty();

        MvcResult primerLogin = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "clienteReservas")
                        .param("password", "panaderia123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cliente"))
                .andReturn();
        MockHttpSession primeraSesion = (MockHttpSession) primerLogin.getRequest().getSession(false);

        mockMvc.perform(get("/cliente").session(primeraSesion))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "Menú de la panadería")));

        MockHttpServletRequestBuilder solicitudReserva = post("/cliente/reservas")
                .with(csrf())
                .session(primeraSesion);
        for (int i = 0; i < productos.size(); i++) {
            Producto producto = productos.get(i);
            solicitudReserva
                    .param("productos[" + i + "].productoId", producto.getId().toString())
                    .param("productos[" + i + "].cantidad", i == 0 ? "2" : "0");
        }
        LocalDate fechaReserva = LocalDate.now().plusDays(2);
        solicitudReserva.param("fechaReserva", fechaReserva.toString());

        mockMvc.perform(solicitudReserva)
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cliente?reservada"));

        Reserva reservaGuardada = reservaRepository
                .findByUsuarioIdOrderByFechaCreacionDesc(cliente.getId())
                .get(0);
        assertThat(reservaGuardada.getFechaReserva()).isEqualTo(fechaReserva);
        assertThat(reservaGuardada.getLineas()).hasSize(1);
        assertThat(reservaGuardada.getLineas().get(0).getCantidad()).isEqualTo(2);
        assertThat(reservaGuardada.getTotal())
                .isEqualByComparingTo(productos.get(0).getPrecio().multiply(java.math.BigDecimal.valueOf(2)));

        mockMvc.perform(post("/logout").with(csrf()).session(primeraSesion))
                .andExpect(status().is3xxRedirection());

        MvcResult segundoLogin = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "clienteReservas")
                        .param("password", "panaderia123"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        MockHttpSession segundaSesion = (MockHttpSession) segundoLogin.getRequest().getSession(false);

        mockMvc.perform(get("/cliente").session(segundaSesion))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        reservaGuardada.getLineas().get(0).getNombreProducto())))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("2 ×")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(fechaReserva.toString())));
    }

    @Test
    void noGuardaUnaReservaSinProductosSeleccionados() throws Exception {
        usuarioRepository.save(new Usuario(
                "clienteSinReserva", passwordEncoder.encode("panaderia123"), Rol.USER));
        MockHttpSession sesion = (MockHttpSession) mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "clienteSinReserva")
                        .param("password", "panaderia123"))
                .andReturn().getRequest().getSession(false);

        MockHttpServletRequestBuilder solicitud = post("/cliente/reservas").with(csrf()).session(sesion);
        List<Producto> productos = productoRepository.findAll();
        for (int i = 0; i < productos.size(); i++) {
            solicitud
                    .param("productos[" + i + "].productoId", productos.get(i).getId().toString())
                    .param("productos[" + i + "].cantidad", "0");
        }

        mockMvc.perform(solicitud)
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "Selecciona al menos un producto para reservar.")));
        assertThat(reservaRepository.findByUsuarioIdOrderByFechaCreacionDesc(
                usuarioRepository.findByNombreIgnoreCase("clienteSinReserva").orElseThrow().getId()))
                .isEmpty();
    }

    @Test
    void noPermiteReservarParaUnDiaAnteriorAHoy() throws Exception {
        Usuario cliente = usuarioRepository.save(new Usuario(
                "clienteFechaPasada", passwordEncoder.encode("panaderia123"), Rol.USER));
        MockHttpSession sesion = (MockHttpSession) mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "clienteFechaPasada")
                        .param("password", "panaderia123"))
                .andReturn().getRequest().getSession(false);
        List<Producto> productos = productoRepository.findAll();
        MockHttpServletRequestBuilder solicitud = post("/cliente/reservas")
                .with(csrf())
                .session(sesion)
                .param("fechaReserva", LocalDate.now().minusDays(1).toString());
        for (int i = 0; i < productos.size(); i++) {
            solicitud
                    .param("productos[" + i + "].productoId", productos.get(i).getId().toString())
                    .param("productos[" + i + "].cantidad", i == 0 ? "1" : "0");
        }

        mockMvc.perform(solicitud)
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "El día de la reserva no puede ser anterior a hoy.")));
        assertThat(reservaRepository.findByUsuarioIdOrderByFechaCreacionDesc(cliente.getId()))
                .isEmpty();
    }

    @Test
    void personalConsultaLasReservasAgrupadasPorCliente() throws Exception {
        Usuario primerCliente = usuarioRepository.save(new Usuario(
                "anaReservas", passwordEncoder.encode("panaderia123"), Rol.USER));
        Usuario segundoCliente = usuarioRepository.save(new Usuario(
                "beaReservas", passwordEncoder.encode("panaderia123"), Rol.USER));
        Producto producto = productoRepository.findAll().get(0);

        reservaService.crear(primerCliente, List.of(new ReservaProductoForm(producto.getId(), 2)));
        reservaService.crear(primerCliente, List.of(new ReservaProductoForm(producto.getId(), 1)));
        reservaService.crear(segundoCliente, List.of(new ReservaProductoForm(producto.getId(), 3)));
        usuarioRepository.save(new Usuario(
                "clienteSinReservas", passwordEncoder.encode("panaderia123"), Rol.USER));

        mockMvc.perform(get("/personal").with(user("personal").roles("PERSONAL")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("anaReservas")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("beaReservas")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("3 reserva(s)")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("3 unidad(es)")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("clienteSinReservas"))));
    }

    @Test
    void personalResuelveReservasPendientesYElClienteVeLosEstados() throws Exception {
        Usuario cliente = usuarioRepository.save(new Usuario(
                "clienteEstados", passwordEncoder.encode("panaderia123"), Rol.USER));
        Producto producto = productoRepository.findAll().get(0);
        Reserva completada = reservaService.crear(
                cliente, List.of(new ReservaProductoForm(producto.getId(), 1)));
        Reserva rechazada = reservaService.crear(
                cliente, List.of(new ReservaProductoForm(producto.getId(), 2)));

        assertThat(completada.getEstado()).isEqualTo(EstadoReserva.PENDIENTE);
        assertThat(rechazada.getEstado()).isEqualTo(EstadoReserva.PENDIENTE);

        mockMvc.perform(get("/personal").with(user("personal").roles("PERSONAL")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Pendiente")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Completar")));

        mockMvc.perform(post("/personal/reservas/{id}/estado", completada.getId())
                        .with(user("personal").roles("PERSONAL"))
                        .with(csrf())
                        .param("estado", "COMPLETADA"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/personal?actualizada"));

        mockMvc.perform(post("/personal/reservas/{id}/estado", rechazada.getId())
                        .with(user("personal").roles("PERSONAL"))
                        .with(csrf())
                        .param("estado", "RECHAZADA"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/personal?actualizada"));

        assertThat(reservaRepository.findById(completada.getId()).orElseThrow().getEstado())
                .isEqualTo(EstadoReserva.COMPLETADA);
        assertThat(reservaRepository.findById(rechazada.getId()).orElseThrow().getEstado())
                .isEqualTo(EstadoReserva.RECHAZADA);

        mockMvc.perform(post("/personal/reservas/{id}/estado", completada.getId())
                        .with(user("personal").roles("PERSONAL"))
                        .with(csrf())
                        .param("estado", "RECHAZADA"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/personal?error"));

        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "clienteEstados")
                        .param("password", "panaderia123"))
                .andReturn().getRequest().getSession(false);
        mockMvc.perform(get("/cliente").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Completada")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Rechazada")));
    }

    @Test
    void clienteCancelaSusReservasAunqueYaEstuvieranResueltas() throws Exception {
        Usuario cliente = usuarioRepository.save(new Usuario(
                "clienteCancelaciones", passwordEncoder.encode("panaderia123"), Rol.USER));
        Usuario otroCliente = usuarioRepository.save(new Usuario(
                "otroCliente", passwordEncoder.encode("panaderia123"), Rol.USER));
        Producto producto = productoRepository.findAll().get(0);

        Reserva pendiente = reservaService.crear(
                cliente, List.of(new ReservaProductoForm(producto.getId(), 1)));
        Reserva completada = reservaService.crear(
                cliente, List.of(new ReservaProductoForm(producto.getId(), 2)));
        Reserva rechazada = reservaService.crear(
                cliente, List.of(new ReservaProductoForm(producto.getId(), 3)));
        Reserva deOtroCliente = reservaService.crear(
                otroCliente, List.of(new ReservaProductoForm(producto.getId(), 4)));
        reservaService.actualizarEstado(completada.getId(), EstadoReserva.COMPLETADA);
        reservaService.actualizarEstado(rechazada.getId(), EstadoReserva.RECHAZADA);
        reservaService.actualizarEstado(deOtroCliente.getId(), EstadoReserva.COMPLETADA);

        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "clienteCancelaciones")
                        .param("password", "panaderia123"))
                .andReturn().getRequest().getSession(false);

        for (Reserva reserva : List.of(pendiente, completada, rechazada)) {
            mockMvc.perform(post("/cliente/reservas/{id}/cancelar", reserva.getId())
                            .with(csrf())
                            .session(session))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/cliente?cancelada"));
        }

        mockMvc.perform(post("/cliente/reservas/{id}/cancelar", deOtroCliente.getId())
                        .with(csrf())
                        .session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cliente?errorCancelacion"));

        for (Reserva reserva : List.of(pendiente, completada, rechazada)) {
            assertThat(reservaRepository.findById(reserva.getId()).orElseThrow().getEstado())
                    .isEqualTo(EstadoReserva.CANCELADA);
        }
        assertThat(reservaRepository.findById(deOtroCliente.getId()).orElseThrow().getEstado())
                .isEqualTo(EstadoReserva.COMPLETADA);

        mockMvc.perform(get("/cliente").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Cancelada")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Cancelar reserva"))));

        mockMvc.perform(get("/personal").with(user("personal").roles("PERSONAL")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Cancelada")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString(">Completar<"))));
    }

    @Test
    void personalAgrupaPorDiaYFiltraLasReservasPorFecha() throws Exception {
        Usuario cliente = usuarioRepository.save(new Usuario(
                "clientePorFecha", passwordEncoder.encode("panaderia123"), Rol.USER));
        Producto producto = productoRepository.findAll().get(0);
        LocalDate fechaReserva = LocalDate.now().plusDays(2);
        reservaService.crear(
                cliente, fechaReserva, List.of(new ReservaProductoForm(producto.getId(), 2)));

        mockMvc.perform(get("/personal").with(user("personal").roles("PERSONAL")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(fechaReserva.toString())))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(producto.getNombre())))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("clientePorFecha")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("2 unidad(es)")));

        mockMvc.perform(get("/personal")
                        .param("fecha", fechaReserva.toString())
                        .with(user("personal").roles("PERSONAL")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("clientePorFecha")));

        mockMvc.perform(get("/personal")
                        .param("fecha", fechaReserva.minusDays(1).toString())
                        .with(user("personal").roles("PERSONAL")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "No hay reservas para la fecha seleccionada.")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("clientePorFecha"))));
    }

    @Test
    void personalDescargaCsvFiltradoPorFecha() throws Exception {
        Usuario clienteIncluido = usuarioRepository.save(new Usuario(
                "anaExportacion", passwordEncoder.encode("panaderia123"), Rol.USER));
        Usuario clienteExcluido = usuarioRepository.save(new Usuario(
                "fueraDeFecha", passwordEncoder.encode("panaderia123"), Rol.USER));
        Producto producto = productoRepository.findAll().get(0);
        LocalDate fechaReserva = LocalDate.now().plusDays(2);
        reservaService.crear(
                clienteIncluido, fechaReserva, List.of(new ReservaProductoForm(producto.getId(), 2)));
        reservaService.crear(
                clienteExcluido, fechaReserva.plusDays(1),
                List.of(new ReservaProductoForm(producto.getId(), 1)));

        mockMvc.perform(get("/personal/reservas/exportar")
                        .param("fecha", fechaReserva.toString())
                        .with(user("personal").roles("PERSONAL")))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type",
                        org.hamcrest.Matchers.containsString("text/csv")))
                .andExpect(header().string("Content-Disposition",
                        org.hamcrest.Matchers.containsString("filename=\"reservas.csv\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("anaExportacion")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("fueraDeFecha"))));
    }

    @Test
    void clienteNoPuedeDescargarCsvDeReservasDelPersonal() throws Exception {
        mockMvc.perform(get("/personal/reservas/exportar")
                        .with(user("cliente").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void administradorEntraAlPortalPersonalYEsLaUnicaCuentaQuePuedeEliminarReservas() throws Exception {
        Usuario admin = usuarioRepository.findByNombreIgnoreCase("admin").orElseThrow();
        assertThat(admin.getRol()).isEqualTo(Rol.ADMIN);
        assertThat(passwordEncoder.matches("test-admin-password", admin.getPassword())).isTrue();

        MvcResult resultado = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("portal", "personal")
                        .param("username", "admin")
                        .param("password", "test-admin-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/personal"))
                .andReturn();
        MockHttpSession sesionAdmin = (MockHttpSession) resultado.getRequest().getSession(false);

        Usuario cliente = usuarioRepository.save(new Usuario(
                "clienteEliminar", passwordEncoder.encode("panaderia123"), Rol.USER));
        Producto producto = productoRepository.findAll().get(0);
        Reserva reserva = reservaService.crear(
                cliente, List.of(new ReservaProductoForm(producto.getId(), 1)));

        mockMvc.perform(get("/personal").session(sesionAdmin))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Eliminar reserva")));

        mockMvc.perform(post("/admin/reservas/{id}/eliminar", reserva.getId())
                        .with(user("personal").roles("PERSONAL"))
                        .with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/reservas/{id}/eliminar", reserva.getId())
                        .with(user("clienteEliminar").roles("USER"))
                        .with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/admin/reservas/{id}/eliminar", reserva.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/personal?eliminada"));

        assertThat(reservaRepository.findById(reserva.getId())).isEmpty();
        mockMvc.perform(get("/personal").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "No hay reservas para la fecha seleccionada.")));
    }
}
