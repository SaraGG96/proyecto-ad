package com.equipo.proyecto.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.equipo.proyecto.model.Reserva;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    @EntityGraph(attributePaths = {"lineas", "lineas.producto"})
    List<Reserva> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);

    @EntityGraph(attributePaths = {"usuario", "lineas"})
    List<Reserva> findAllByOrderByFechaCreacionDesc();
}
