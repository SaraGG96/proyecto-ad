package com.equipo.proyecto.controller;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.equipo.proyecto.model.Producto;
import com.equipo.proyecto.model.Reserva;
import com.equipo.proyecto.model.Rol;
import com.equipo.proyecto.model.Usuario;
import com.equipo.proyecto.repository.ProductoRepository;
import com.equipo.proyecto.repository.ReservaRepository;
import com.equipo.proyecto.repository.UsuarioRepository;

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
class AdminMenuControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void soloAdminPuedeGestionarElMenu() throws Exception {
        mockMvc.perform(get("/admin/menu").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Menú de la panadería")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Piezas normales")));

        mockMvc.perform(get("/admin/menu").with(user("personal").roles("PERSONAL")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/menu").with(user("cliente").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminPuedeEditarNombreYPrecioSinCambiarLaDescripcion() throws Exception {
        Producto producto = productoRepository.findAll().get(0);
        String descripcion = producto.getDescripcion();

        mockMvc.perform(post("/admin/menu/{id}/editar", producto.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("nombre", "Artículo actualizado")
                        .param("precio", "9.45"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/menu?actualizado"));

        Producto actualizado = productoRepository.findById(producto.getId()).orElseThrow();
        assertThat(actualizado.getNombre()).isEqualTo("Artículo actualizado");
        assertThat(actualizado.getPrecio()).isEqualByComparingTo("9.45");
        assertThat(actualizado.getDescripcion()).isEqualTo(descripcion);
    }

    @Test
    void eliminarArticuloBorraSoloSusLineasYConservaLasReservas() throws Exception {
        Producto productoBorrado = productoRepository.findAll().get(0);
        Producto productoRestante = productoRepository.findAll().get(1);
        Usuario cliente = usuarioRepository.save(new Usuario("clienteMenu", "hash", Rol.USER));

        Reserva reservaConVariosArticulos = new Reserva(cliente, LocalDate.now());
        reservaConVariosArticulos.agregarLinea(productoBorrado, 2);
        reservaConVariosArticulos.agregarLinea(productoRestante, 1);
        reservaRepository.save(reservaConVariosArticulos);

        Reserva reservaConUnArticulo = new Reserva(cliente, LocalDate.now());
        reservaConUnArticulo.agregarLinea(productoBorrado, 1);
        reservaRepository.save(reservaConUnArticulo);

        mockMvc.perform(post("/admin/menu/{id}/eliminar", productoBorrado.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/menu?eliminado"));

        assertThat(productoRepository.findById(productoBorrado.getId())).isEmpty();
        Reserva reservaActualizada = reservaRepository.findById(reservaConVariosArticulos.getId())
                .orElseThrow();
        assertThat(reservaActualizada.getLineas()).hasSize(1);
        assertThat(reservaActualizada.getLineas().get(0).getNombreProducto())
                .isEqualTo(productoRestante.getNombre());
        assertThat(reservaActualizada.getTotal())
                .isEqualByComparingTo(productoRestante.getPrecio());

        Reserva reservaVacia = reservaRepository.findById(reservaConUnArticulo.getId()).orElseThrow();
        assertThat(reservaVacia.getLineas()).isEmpty();
    }

    @Test
    void noPermiteGuardarUnPrecioCero() throws Exception {
        Producto producto = productoRepository.findAll().get(0);
        BigDecimal precioOriginal = producto.getPrecio();

        mockMvc.perform(post("/admin/menu/{id}/editar", producto.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("nombre", producto.getNombre())
                        .param("precio", "0"))
                .andExpect(status().isOk());

        assertThat(productoRepository.findById(producto.getId()).orElseThrow().getPrecio())
                .isEqualByComparingTo(precioOriginal);
    }
}
