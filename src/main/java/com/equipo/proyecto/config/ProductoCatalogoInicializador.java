package com.equipo.proyecto.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.equipo.proyecto.model.Producto;
import com.equipo.proyecto.repository.ProductoRepository;

@Component
public class ProductoCatalogoInicializador implements ApplicationRunner {

    private final ProductoRepository productoRepository;

    public ProductoCatalogoInicializador(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        if (productoRepository.count() > 0) {
            return;
        }

        List<Producto> productos = List.of(
                nuevoProducto("Barra de masa madre", "Pan de corteza crujiente, horneado cada mañana.", "1.80"),
                nuevoProducto("Croissant de mantequilla", "Hojaldre ligero y recién hecho.", "1.50"),
                nuevoProducto("Napolitana de chocolate", "Masa hojaldrada con chocolate.", "1.75"),
                nuevoProducto("Empanada vegetal", "Relleno de verduras de temporada.", "2.40"),
                nuevoProducto("Porción de tarta de queso", "Tarta cremosa, hecha en casa.", "3.25"));
        productoRepository.saveAll(productos);
    }

    private Producto nuevoProducto(String nombre, String descripcion, String precio) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(new BigDecimal(precio));
        return producto;
    }
}
