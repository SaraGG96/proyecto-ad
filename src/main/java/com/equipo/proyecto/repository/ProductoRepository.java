package com.equipo.proyecto.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.equipo.proyecto.model.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
}
