package com.equipo.proyecto.repository;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.equipo.proyecto.model.Producto;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ProductoRepositoryTest {

    @Autowired
    private ProductoRepository productoRepository;

    @Test
    void guardaConsultaActualizaYEliminaUnProducto() {
        Producto producto = nuevoProducto("Barra de pan", "Pan tradicional", "1.25");
        Producto guardado = productoRepository.save(producto);

        Optional<Producto> encontrado = productoRepository.findById(guardado.getId());
        assertThat(encontrado).isPresent();
        assertThat(encontrado.get().getNombre()).isEqualTo("Barra de pan");
        assertThat(encontrado.get().getPrecio()).isEqualByComparingTo("1.25");

        guardado.setPrecio(new BigDecimal("1.50"));
        productoRepository.save(guardado);
        assertThat(productoRepository.findById(guardado.getId()).orElseThrow().getPrecio())
                .isEqualByComparingTo("1.50");

        productoRepository.deleteById(guardado.getId());
        assertThat(productoRepository.findById(guardado.getId())).isEmpty();
    }

    private Producto nuevoProducto(String nombre, String descripcion, String precio) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(new BigDecimal(precio));
        return producto;
    }
}
