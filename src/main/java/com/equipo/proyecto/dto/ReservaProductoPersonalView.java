package com.equipo.proyecto.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.equipo.proyecto.model.EstadoReserva;

public record ReservaProductoPersonalView(
        LocalDate fecha,
        String nombreProducto,
        Long reservaId,
        String nombreCliente,
        int cantidad,
        BigDecimal subtotal,
        EstadoReserva estado) {
}
