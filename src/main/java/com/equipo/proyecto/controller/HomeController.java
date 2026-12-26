package com.equipo.proyecto.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import java.io.IOException;
import java.util.stream.Collectors;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.equipo.proyecto.dto.ReservaProductoPersonalView;
import com.equipo.proyecto.model.EstadoReserva;
import com.equipo.proyecto.model.Reserva;
import com.equipo.proyecto.service.ReservaInvalidaException;
import com.equipo.proyecto.service.ReservaService;
import com.equipo.proyecto.service.ExportadorReservasCsv;

@Controller
public class HomeController {
    private final ReservaService reservaService;
    private final ExportadorReservasCsv exportadorReservasCsv;

    public HomeController(ReservaService reservaService, ExportadorReservasCsv exportadorReservasCsv) {
        this.reservaService = reservaService;
        this.exportadorReservasCsv = exportadorReservasCsv;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/personal")
    public String portalPersonal(
            Authentication authentication,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            Model model) {
        List<Reserva> reservas = fecha == null
                ? reservaService.listarTodas()
                : reservaService.listarPorFecha(fecha);
        Map<LocalDate, Map<String, List<ReservaProductoPersonalView>>> reservasPorDia = reservas.stream()
                .flatMap(reserva -> reserva.getLineas().stream()
                        .map(linea -> new ReservaProductoPersonalView(
                                reserva.getFechaReserva(),
                                linea.getNombreProducto(),
                                reserva.getId(),
                                reserva.getUsuario().getNombre(),
                                linea.getCantidad(),
                                linea.getSubtotal(),
                                reserva.getEstado())))
                .collect(Collectors.groupingBy(
                        ReservaProductoPersonalView::fecha,
                        LinkedHashMap::new,
                        Collectors.groupingBy(
                                ReservaProductoPersonalView::nombreProducto,
                                LinkedHashMap::new,
                                Collectors.toList())));
        model.addAttribute("reservasPorDia", reservasPorDia);
        model.addAttribute("fechaSeleccionada", fecha == null ? "" : fecha.toString());
        model.addAttribute("esAdmin", authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority())));
        return "personal";
    }

    @GetMapping("/personal/reservas/exportar")
    public ResponseEntity<byte[]> exportarReservas(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) throws IOException {
        List<Reserva> reservas = fecha == null
                ? reservaService.listarTodas()
                : reservaService.listarPorFecha(fecha);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"reservas.csv\"")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(exportadorReservasCsv.exportar(reservas));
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

    @PostMapping("/admin/reservas/{id}/eliminar")
    public String eliminarReserva(
            @PathVariable Long id,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        try {
            reservaService.eliminar(id);
            return fecha == null
                    ? "redirect:/personal?eliminada"
                    : "redirect:/personal?fecha=" + fecha + "&eliminada";
        } catch (EntityNotFoundException exception) {
            return fecha == null
                    ? "redirect:/personal?errorEliminacion"
                    : "redirect:/personal?fecha=" + fecha + "&errorEliminacion";
        }
    }

    @GetMapping("/login-personal")
    public String loginPersonal() {
        return "personal-login";
    }
}
