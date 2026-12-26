package com.equipo.proyecto.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.equipo.proyecto.model.Producto;
import com.equipo.proyecto.repository.ProductoRepository;
import com.equipo.proyecto.repository.ReservaLineaRepository;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final ReservaLineaRepository reservaLineaRepository;

    public ProductoService(
            ProductoRepository productoRepository,
            ReservaLineaRepository reservaLineaRepository) {
        this.productoRepository = productoRepository;
        this.reservaLineaRepository = reservaLineaRepository;
    }

    @Transactional(readOnly = true)
    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Producto> buscarPorId(Long id) {
        return productoRepository.findById(id);
    }

    @Transactional
    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }

    @Transactional
    public Producto actualizar(Long id, Producto datosActualizados) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe el producto con ID " + id));

        producto.setNombre(datosActualizados.getNombre());
        producto.setDescripcion(datosActualizados.getDescripcion());
        producto.setPrecio(datosActualizados.getPrecio());
        producto.setDisponible(datosActualizados.isDisponible());

        return productoRepository.save(producto);
    }

    @Transactional
    public Producto actualizarDatosMenu(Long id, String nombre, BigDecimal precio) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe el producto con ID " + id));
        producto.setNombre(nombre.trim());
        producto.setPrecio(precio);
        return productoRepository.save(producto);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new EntityNotFoundException("No existe el producto con ID " + id);
        }
        reservaLineaRepository.eliminarPorProductoId(id);
        productoRepository.deleteById(id);
    }
}
