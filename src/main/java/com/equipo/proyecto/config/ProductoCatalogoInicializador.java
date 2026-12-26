package com.equipo.proyecto.config;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.equipo.proyecto.model.EstadoCatalogo;
import com.equipo.proyecto.model.Producto;
import com.equipo.proyecto.repository.EstadoCatalogoRepository;
import com.equipo.proyecto.repository.ProductoRepository;

@Component
public class ProductoCatalogoInicializador implements ApplicationRunner {

    private static final String CATALOGO_INICIALIZADO = "menu-panaderia-v1";
    private static final String DESCRIPCION_UNIDAD = "Precio por unidad.";
    private static final String DESCRIPCION_KILO = "Precio por kilo completo. Cada unidad equivale a 1 kg.";

    private final ProductoRepository productoRepository;
    private final EstadoCatalogoRepository estadoCatalogoRepository;

    public ProductoCatalogoInicializador(
            ProductoRepository productoRepository,
            EstadoCatalogoRepository estadoCatalogoRepository) {
        this.productoRepository = productoRepository;
        this.estadoCatalogoRepository = estadoCatalogoRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        if (estadoCatalogoRepository.existsById(CATALOGO_INICIALIZADO)) {
            return;
        }

        List<Producto> catalogo = catalogoReal();
        Set<String> nombresCatalogo = new HashSet<>();
        catalogo.forEach(producto -> nombresCatalogo.add(producto.getNombre()));

        Map<String, Producto> existentesPorNombre = new HashMap<>();
        for (Producto existente : productoRepository.findAll()) {
            if (!nombresCatalogo.contains(existente.getNombre())
                    || existentesPorNombre.containsKey(existente.getNombre())) {
                productoRepository.delete(existente);
            } else {
                existentesPorNombre.put(existente.getNombre(), existente);
            }
        }

        List<Producto> productos = catalogo.stream()
                .map(datos -> actualizarOCrear(datos, existentesPorNombre))
                .toList();
        productoRepository.saveAll(productos);
        estadoCatalogoRepository.save(new EstadoCatalogo(CATALOGO_INICIALIZADO));
    }

    private Producto actualizarOCrear(Producto datos, Map<String, Producto> existentesPorNombre) {
        Producto producto = existentesPorNombre.get(datos.getNombre());
        if (producto == null) {
            producto = datos;
        } else {
            producto.setDescripcion(datos.getDescripcion());
            producto.setPrecio(datos.getPrecio());
            producto.setDisponible(true);
        }
        return producto;
    }

    private List<Producto> catalogoReal() {
        List<Producto> productos = new ArrayList<>();
        agregar(productos, "Piezas normales", "2.30");
        agregar(productos, "Pastel especial", "2.40");
        agregar(productos, "Merenguitos", "1.00");

        agregar(productos, "Piezas bollería", "2.15");
        agregar(productos, "Donuts", "1.40");
        agregar(productos, "Curasanes", "1.35");
        agregar(productos, "Rocas", "1.20");
        agregar(productos, "Cocos", "0.80");
        agregar(productos, "Holandesa", "1.20");
        agregar(productos, "Galleta de limón", "0.30");
        agregar(productos, "Tartaleta de Santiago", "2.40");
        agregar(productos, "Palmeritas", "0.50");
        agregar(productos, "Bollo de leche", "1.15");
        agregar(productos, "Bicas", "7.00");
        agregar(productos, "Queikes", "6.00");
        agregar(productos, "Bizcochón", "7.50");

        agregarPorKilo(productos, "Hojaldritas", "15.00");
        agregarPorKilo(productos, "Rosquillas de anís", "13.00");
        agregarPorKilo(productos, "Empanadas", "12.00");
        agregarPorKilo(productos, "Masa de hojaldre", "15.00");
        agregarPorKilo(productos, "Masa normal", "4.00");
        agregarPorKilo(productos, "Pan artesano", "4.00");
        agregarPorKilo(productos, "Pan de centeno", "4.00");
        agregarPorKilo(productos, "Pan de maíz", "5.50");

        agregarPorKilo(productos, "Tartas", "28.00");
        agregarPorKilo(productos, "Nata", "11.00");
        agregarPorKilo(productos, "Pastas", "28.00");
        agregarPorKilo(productos, "Pastel", "28.00");
        agregarPorKilo(productos, "Mantecados", "15.00");
        agregarPorKilo(productos, "Tarta de queso", "15.00");
        agregarPorKilo(productos, "Tarta Austriaca", "15.00");
        agregarPorKilo(productos, "Tarta de manzana", "15.00");
        agregarPorKilo(productos, "Tarta de Santiago", "25.00");
        agregarPorKilo(productos, "Brazo de gitano", "20.00");
        agregarPorKilo(productos, "Roscón normal", "20.00");
        agregarPorKilo(productos, "Roscón especial", "25.00");

        agregar(productos, "Panetone", "7.50");
        agregarPorKilo(productos, "Turrón", "40.00");
        agregarPorKilo(productos, "Mazapán", "40.00");
        agregarPorKilo(productos, "Pionono", "30.00");
        agregarPorKilo(productos, "Canapés", "30.00");
        agregar(productos, "Asados", "10.00");

        agregar(productos, "Orejas", "2.60");
        agregar(productos, "Filloas", "1.20");
        agregar(productos, "Buñuelos", "0.50");
        return productos;
    }

    private void agregar(List<Producto> productos, String nombre, String precio) {
        productos.add(nuevoProducto(nombre, DESCRIPCION_UNIDAD, precio));
    }

    private void agregarPorKilo(List<Producto> productos, String nombre, String precio) {
        productos.add(nuevoProducto(
                "Kilo de " + nombre.toLowerCase(Locale.ROOT), DESCRIPCION_KILO, precio));
    }

    private Producto nuevoProducto(String nombre, String descripcion, String precio) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(new BigDecimal(precio));
        return producto;
    }
}
