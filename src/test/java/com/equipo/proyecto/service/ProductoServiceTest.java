package com.equipo.proyecto.service;

import java.math.BigDecimal;
import java.util.Optional;

import jakarta.persistence.EntityNotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.equipo.proyecto.model.Producto;
import com.equipo.proyecto.repository.ProductoRepository;
import com.equipo.proyecto.repository.ReservaLineaRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private ReservaLineaRepository reservaLineaRepository;

    @InjectMocks
    private ProductoService productoService;

    @Test
    void actualizaUnProductoExistente() {
        Producto existente = nuevoProducto("Barra de pan", "Pan tradicional", "1.25");
        Producto cambios = nuevoProducto("Barra integral", "Pan integral", "1.50");
        when(productoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(productoRepository.save(existente)).thenReturn(existente);

        Producto actualizado = productoService.actualizar(1L, cambios);

        assertThat(actualizado.getNombre()).isEqualTo("Barra integral");
        assertThat(actualizado.getDescripcion()).isEqualTo("Pan integral");
        assertThat(actualizado.getPrecio()).isEqualByComparingTo("1.50");
        verify(productoRepository).save(existente);
    }

    @Test
    void noActualizaUnProductoInexistente() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> productoService.actualizar(99L, nuevoProducto("Bizcocho", "Bizcocho casero", "3.00")));

        verify(productoRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    private Producto nuevoProducto(String nombre, String descripcion, String precio) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(new BigDecimal(precio));
        return producto;
    }
}
