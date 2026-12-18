package com.equipo.proyecto.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public class ReservaForm {

    @Valid
    @NotEmpty(message = "No hay productos para reservar.")
    private List<ReservaProductoForm> productos = new ArrayList<>();

    public List<ReservaProductoForm> getProductos() {
        return productos;
    }

    public void setProductos(List<ReservaProductoForm> productos) {
        this.productos = productos;
    }
}
