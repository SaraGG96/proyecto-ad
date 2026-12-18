package com.equipo.proyecto.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.equipo.proyecto.model.EstadoReserva;
import com.equipo.proyecto.model.Reserva;
import com.equipo.proyecto.service.ReservaInvalidaException;
import com.equipo.proyecto.service.ReservaService;

@Controller
public class HomeController {
    private final ReservaService reservaService;

    public HomeController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/personal")
    public String portalPersonal(Model model) {
        Map<String, List<Reserva>> reservasPorCliente = reservaService.listarTodas().stream()
                .collect(Collectors.groupingBy(
                        reserva -> reserva.getUsuario().getNombre(),
                        LinkedHashMap::new,
                        Collectors.toList()));
        model.addAttribute("reservasPorCliente", reservasPorCliente);
        return "personal";
    }

    @PostMapping("/personal/reservas/{id}/estado")
    public String actualizarEstado(
            @PathVariable Long id,
            @RequestParam EstadoReserva estado) {
        try {
            reservaService.actualizarEstado(id, estado);
            return "redirect:/personal?actualizada";
        } catch (ReservaInvalidaException | EntityNotFoundException exception) {
            return "redirect:/personal?error";
        }
    }

    @GetMapping("/login-personal")
    public String loginPersonal() {
        return "personal-login";
    }
}
