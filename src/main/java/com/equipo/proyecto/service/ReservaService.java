package com.equipo.proyecto.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;

import com.equipo.proyecto.dto.ReservaProductoForm;
import com.equipo.proyecto.model.EstadoReserva;
import com.equipo.proyecto.model.Producto;
import com.equipo.proyecto.model.Reserva;
import com.equipo.proyecto.model.Usuario;
import com.equipo.proyecto.repository.ProductoRepository;
import com.equipo.proyecto.repository.ReservaRepository;
import com.equipo.proyecto.repository.UsuarioRepository;

@Service
public class ReservaService {

    private final ProductoRepository productoRepository;
    private final ReservaRepository reservaRepository;
    private final UsuarioRepository usuarioRepository;

    public ReservaService(
            ProductoRepository productoRepository,
            ReservaRepository reservaRepository,
            UsuarioRepository usuarioRepository) {
        this.productoRepository = productoRepository;
        this.reservaRepository = reservaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Reserva crear(Usuario usuario, List<ReservaProductoForm> productosSolicitados) {
        return crear(usuario, LocalDate.now(), productosSolicitados);
    }

    @Transactional
    public Reserva crear(
            Usuario usuario,
            LocalDate fechaReserva,
            List<ReservaProductoForm> productosSolicitados) {
        if (fechaReserva == null || fechaReserva.isBefore(LocalDate.now())) {
            throw new ReservaInvalidaException("El día de la reserva no puede ser anterior a hoy.");
        }
        if (productosSolicitados == null || productosSolicitados.isEmpty()) {
            throw new ReservaInvalidaException("Selecciona al menos un producto.");
        }

        Set<Long> productosIncluidos = new HashSet<>();
        Usuario cliente = usuarioRepository.getReferenceById(usuario.getId());
        Reserva reserva = new Reserva(cliente, fechaReserva);

        for (ReservaProductoForm solicitado : productosSolicitados) {
            if (solicitado.getProductoId() == null || !productosIncluidos.add(solicitado.getProductoId())) {
                throw new ReservaInvalidaException("La lista de productos no es válida. Actualiza la página.");
            }
            if (solicitado.getCantidad() < 0 || solicitado.getCantidad() > 99) {
                throw new ReservaInvalidaException("La cantidad debe estar entre 0 y 99.");
            }
            if (solicitado.getCantidad() == 0) {
                continue;
            }

            Producto producto = productoRepository.findById(solicitado.getProductoId())
                    .filter(Producto::isDisponible)
                    .orElseThrow(() -> new ReservaInvalidaException(
                            "Uno de los productos ya no está disponible. Actualiza la página."));
            reserva.agregarLinea(producto, solicitado.getCantidad());
        }

        if (reserva.getLineas().isEmpty()) {
            throw new ReservaInvalidaException("Selecciona al menos un producto para reservar.");
        }

        return reservaRepository.save(reserva);
    }

    @Transactional(readOnly = true)
    public List<Reserva> listarDeCliente(Long usuarioId) {
        return reservaRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId);
    }

    @Transactional(readOnly = true)
    public List<Reserva> listarTodas() {
        return reservaRepository.findAllByOrderByFechaCreacionDesc();
    }

    @Transactional(readOnly = true)
    public List<Reserva> listarPorFecha(LocalDate fecha) {
        LocalDateTime inicio = fecha.atStartOfDay();
        return reservaRepository
                .findAllByFechaReservaOrFechaCreacion(fecha, inicio, inicio.plusDays(1));
    }

    @Transactional
    public Reserva actualizarEstado(Long reservaId, EstadoReserva estado) {
        if (estado != EstadoReserva.COMPLETADA && estado != EstadoReserva.RECHAZADA) {
            throw new ReservaInvalidaException("Elige completada o rechazada para resolver la reserva.");
        }

        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No existe la reserva con ID " + reservaId));

        if (reserva.getEstado() != EstadoReserva.PENDIENTE) {
            throw new ReservaInvalidaException("Esta reserva ya ha sido resuelta.");
        }

        reserva.cambiarEstado(estado);
        return reservaRepository.save(reserva);
    }

    @Transactional
    public Reserva cancelar(Long reservaId, Long clienteId) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new ReservaInvalidaException(
                        "La reserva no existe o no pertenece a este cliente."));

        if (!reserva.getUsuario().getId().equals(clienteId)) {
            throw new ReservaInvalidaException(
                    "La reserva no existe o no pertenece a este cliente.");
        }

        reserva.cambiarEstado(EstadoReserva.CANCELADA);
        return reservaRepository.save(reserva);
    }

    @Transactional
    public void eliminar(Long reservaId) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No existe la reserva con ID " + reservaId));
        reservaRepository.delete(reserva);
    }
}
