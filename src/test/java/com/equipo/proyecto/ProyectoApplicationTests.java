package com.equipo.proyecto;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.equipo.proyecto.config.ProductoCatalogoInicializador;
import com.equipo.proyecto.model.Producto;
import com.equipo.proyecto.repository.EstadoCatalogoRepository;
import com.equipo.proyecto.repository.ProductoRepository;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ProyectoApplicationTests {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ProductoCatalogoInicializador catalogoInicializador;

    @Autowired
    private EstadoCatalogoRepository estadoCatalogoRepository;

    @Test
    void contextLoads() {
    }

    @Test
    @Transactional
    void cargaElMenuUnaVezYConservaLosCambiosDeAdministracion() {
        estadoCatalogoRepository.deleteById("menu-panaderia-v1");
        estadoCatalogoRepository.flush();
        Producto productoObsoleto = productoRepository.save(nuevoProducto("Producto obsoleto", "3.00"));
        Producto productoMenu = productoRepository.findAll().stream()
                .filter(producto -> producto.getNombre().equals("Piezas normales"))
                .findFirst()
                .orElseThrow();
        productoMenu.setPrecio(new BigDecimal("1.00"));

        catalogoInicializador.run(null);

        List<Producto> productos = productoRepository.findAll();
        assertThat(productos).hasSize(45);
        assertThat(productoRepository.findById(productoObsoleto.getId())).isEmpty();
        assertThat(productos).allMatch(Producto::isDisponible);
        assertThat(buscarProducto(productos, "Piezas normales").getPrecio())
                .isEqualByComparingTo("2.30");
        assertThat(buscarProducto(productos, "Kilo de pan artesano").getPrecio())
                .isEqualByComparingTo("4.00");
        assertThat(buscarProducto(productos, "Kilo de pan de centeno").getPrecio())
                .isEqualByComparingTo("4.00");
        assertThat(buscarProducto(productos, "Kilo de hojaldritas").getDescripcion())
                .contains("1 kg");

        productoMenu = buscarProducto(productos, "Piezas normales");
        productoMenu.setNombre("Artículo renombrado");
        productoMenu.setPrecio(new BigDecimal("9.45"));
        productoRepository.save(productoMenu);
        Long productoEliminadoId = buscarProducto(productos, "Buñuelos").getId();
        productoRepository.deleteById(productoEliminadoId);

        catalogoInicializador.run(null);

        assertThat(productoRepository.findAll()).hasSize(44);
        assertThat(productoRepository.findById(productoMenu.getId()).orElseThrow().getNombre())
                .isEqualTo("Artículo renombrado");
        assertThat(productoRepository.findById(productoMenu.getId()).orElseThrow().getPrecio())
                .isEqualByComparingTo("9.45");
        assertThat(productoRepository.findById(productoEliminadoId)).isEmpty();
    }

    private Producto buscarProducto(List<Producto> productos, String nombre) {
        return productos.stream()
                .filter(producto -> producto.getNombre().equals(nombre))
                .findFirst()
                .orElseThrow();
    }

    private Producto nuevoProducto(String nombre, String precio) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setPrecio(new BigDecimal(precio));
        return producto;
    }
}
