package com.equipo.proyecto.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.equipo.proyecto.model.EstadoCatalogo;

public interface EstadoCatalogoRepository extends JpaRepository<EstadoCatalogo, String> {
}
