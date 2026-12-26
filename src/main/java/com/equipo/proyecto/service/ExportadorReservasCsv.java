package com.equipo.proyecto.service;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;

import com.equipo.proyecto.model.Reserva;
import com.equipo.proyecto.model.ReservaLinea;

@Service
public class ExportadorReservasCsv {

    private static final CSVFormat FORMATO_CSV = CSVFormat.DEFAULT.builder()
            .setDelimiter(';')
            .setHeader(
                    "Fecha de reserva",
                    "ID de reserva",
                    "Cliente",
                    "Producto",
                    "Cantidad",
                    "Precio unitario",
                    "Subtotal",
                    "Estado")
            .get();

    public byte[] exportar(List<Reserva> reservas) throws IOException {
        StringWriter salida = new StringWriter();
        salida.write('\uFEFF');

        try (CSVPrinter csv = new CSVPrinter(salida, FORMATO_CSV)) {
            for (Reserva reserva : reservas) {
                for (ReservaLinea linea : reserva.getLineas()) {
                    csv.printRecord(
                            reserva.getFechaReserva(),
                            reserva.getId(),
                            protegerTexto(reserva.getUsuario().getNombre()),
                            protegerTexto(linea.getNombreProducto()),
                            linea.getCantidad(),
                            linea.getPrecioUnitario().toPlainString(),
                            linea.getSubtotal().toPlainString(),
                            reserva.getEstado().name());
                }
            }
        }

        return salida.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String protegerTexto(String valor) {
        if (valor.isEmpty()) {
            return valor;
        }

        int primerCaracter = 0;
        while (primerCaracter < valor.length() && Character.isWhitespace(valor.charAt(primerCaracter))) {
            primerCaracter++;
        }
        if (Character.isISOControl(valor.charAt(0))
                || (primerCaracter < valor.length()
                && "=+-@".indexOf(valor.charAt(primerCaracter)) >= 0)) {
            return "'" + valor;
        }
        return valor;
    }
}
