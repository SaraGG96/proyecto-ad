package com.equipo.proyecto.controller;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.equipo.proyecto.dto.ReservaForm;
import com.equipo.proyecto.dto.ReservaProductoForm;
import com.equipo.proyecto.model.Producto;
import com.equipo.proyecto.model.Reserva;
import com.equipo.proyecto.model.Usuario;
import com.equipo.proyecto.service.ReservaInvalidaException;
import com.equipo.proyecto.service.ReservaService;
import com.equipo.proyecto.service.ProductoService;

@Controller
public class ClienteController {

    private final ProductoService productoService;
    private final ReservaService reservaService;

    public ClienteController(ProductoService productoService, ReservaService reservaService) {
        this.productoService = productoService;
        this.reservaService = reservaService;
    }

    @GetMapping("/cliente")
    public String portal(@AuthenticationPrincipal Usuario usuario, Model model) {
        model.addAttribute("nombre", usuario.getNombre());
        model.addAttribute("fechaMinima", LocalDate.now().toString());
        model.addAttribute("productos", productoService.listar().stream()
                .filter(Producto::isDisponible)
                .toList());
        model.addAttribute("reservas", reservaService.listarDeCliente(usuario.getId()));
        model.addAttribute("formulario", crearFormulario());
        return "cliente";
    }

    @PostMapping("/cliente/reservas")
    public String crearReserva(
            @AuthenticationPrincipal Usuario usuario,
            @Valid @ModelAttribute("formulario") ReservaForm formulario,
            BindingResult resultado,
            Model model) {
        if (resultado.hasErrors()) {
            return mostrarPagina(usuario, model, formulario);
        }

        try {
            reservaService.crear(usuario, formulario.getFechaReserva(), formulario.getProductos());
            return "redirect:/cliente?reservada";
        } catch (ReservaInvalidaException exception) {
            model.addAttribute("errorReserva", exception.getMessage());
            return mostrarPagina(usuario, model, formulario);
        }
    }

    @PostMapping("/cliente/reservas/{id}/cancelar")
    public String cancelarReserva(
            @AuthenticationPrincipal Usuario usuario,
            @PathVariable Long id) {
        try {
            reservaService.cancelar(id, usuario.getId());
            return "redirect:/cliente?cancelada";
        } catch (ReservaInvalidaException exception) {
            return "redirect:/cliente?errorCancelacion";
        }
    }

    private String mostrarPagina(Usuario usuario, Model model, ReservaForm formulario) {
        model.addAttribute("nombre", usuario.getNombre());
        model.addAttribute("fechaMinima", LocalDate.now().toString());
        model.addAttribute("productos", productoService.listar().stream()
                .filter(Producto::isDisponible)
                .toList());
        model.addAttribute("reservas", reservaService.listarDeCliente(usuario.getId()));
        model.addAttribute("formulario", formulario);
        return "cliente";
    }

    private ReservaForm crearFormulario() {
        ReservaForm formulario = new ReservaForm();
        List<ReservaProductoForm> productos = productoService.listar().stream()
                .filter(Producto::isDisponible)
                .map(producto -> new ReservaProductoForm(producto.getId(), 0))
                .toList();
        formulario.setProductos(productos);
        return formulario;
    }
}
