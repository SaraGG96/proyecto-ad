package com.equipo.proyecto.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.equipo.proyecto.model.ReservaLinea;

public interface ReservaLineaRepository extends JpaRepository<ReservaLinea, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from ReservaLinea linea where linea.producto.id = :productoId")
    int eliminarPorProductoId(@Param("productoId") Long productoId);
}
