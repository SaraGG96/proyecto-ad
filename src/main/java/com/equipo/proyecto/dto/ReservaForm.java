package com.equipo.proyecto.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

public class ReservaForm {

    @NotNull(message = "Elige el día para la reserva.")
    @FutureOrPresent(message = "El día de la reserva no puede ser anterior a hoy.")
    private LocalDate fechaReserva = LocalDate.now();

    @Valid
    @NotEmpty(message = "No hay productos para reservar.")
    private List<ReservaProductoForm> productos = new ArrayList<>();

    public LocalDate getFechaReserva() {
        return fechaReserva;
    }

    public void setFechaReserva(LocalDate fechaReserva) {
        this.fechaReserva = fechaReserva;
    }

    public List<ReservaProductoForm> getProductos() {
        return productos;
    }

    public void setProductos(List<ReservaProductoForm> productos) {
        this.productos = productos;
    }
}
