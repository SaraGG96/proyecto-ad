package com.equipo.proyecto.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class ReservaProductoForm {

    @NotNull
    private Long productoId;

    @Min(value = 0, message = "La cantidad no puede ser negativa.")
    @Max(value = 99, message = "La cantidad máxima es 99.")
    private int cantidad;

    public ReservaProductoForm() {
    }

    public ReservaProductoForm(Long productoId, int cantidad) {
        this.productoId = productoId;
        this.cantidad = cantidad;
    }

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}
