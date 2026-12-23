package com.equipo.proyecto.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.equipo.proyecto.model.Reserva;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    @EntityGraph(attributePaths = {"lineas", "lineas.producto"})
    List<Reserva> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);

    @EntityGraph(attributePaths = {"usuario", "lineas"})
    List<Reserva> findAllByOrderByFechaCreacionDesc();

    @EntityGraph(attributePaths = {"usuario", "lineas"})
    @Query("""
            select r from Reserva r
            where r.fechaReserva = :fecha
               or (r.fechaReserva is null
                   and r.fechaCreacion >= :inicio
                   and r.fechaCreacion < :fin)
            order by r.fechaCreacion desc
            """)
    List<Reserva> findAllByFechaReservaOrFechaCreacion(
            @Param("fecha") LocalDate fecha,
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);
}
