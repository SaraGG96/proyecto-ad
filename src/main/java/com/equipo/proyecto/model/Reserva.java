package com.equipo.proyecto.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_reserva")
    private LocalDate fechaReserva;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, columnDefinition = "varchar(20) default 'PENDIENTE'")
    private EstadoReserva estado = EstadoReserva.PENDIENTE;

    @OneToMany(mappedBy = "reserva", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReservaLinea> lineas = new ArrayList<>();

    protected Reserva() {
    }

    public Reserva(Usuario usuario, LocalDate fechaReserva) {
        this.usuario = usuario;
        this.fechaCreacion = LocalDateTime.now();
        this.fechaReserva = fechaReserva;
    }

    public void agregarLinea(Producto producto, int cantidad) {
        lineas.add(new ReservaLinea(
                this, producto, producto.getNombre(), producto.getPrecio(), cantidad));
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDate getFechaReserva() {
        return fechaReserva == null ? fechaCreacion.toLocalDate() : fechaReserva;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public void cambiarEstado(EstadoReserva estado) {
        this.estado = estado;
    }

    public List<ReservaLinea> getLineas() {
        return lineas;
    }

    public BigDecimal getTotal() {
        return lineas.stream()
                .map(ReservaLinea::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
