package com.equipo.proyecto.service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.junit.jupiter.api.Test;

import com.equipo.proyecto.model.Producto;
import com.equipo.proyecto.model.Reserva;
import com.equipo.proyecto.model.Rol;
import com.equipo.proyecto.model.Usuario;

import static org.assertj.core.api.Assertions.assertThat;

class ExportadorReservasCsvTest {

    private final ExportadorReservasCsv exportador = new ExportadorReservasCsv();

    @Test
    void exportaFilasCsvConSeparadoresYProtegeCeldasDeFormula() throws Exception {
        Usuario cliente = new Usuario("=2+2", "hash", Rol.USER);
        Producto producto = new Producto();
        producto.setNombre("Pan; \"especial\"");
        producto.setPrecio(new BigDecimal("2.50"));
        Reserva reserva = new Reserva(cliente, LocalDate.of(2026, 12, 28));
        reserva.agregarLinea(producto, 2);

        String contenido = new String(
                exportador.exportar(List.of(reserva)), StandardCharsets.UTF_8);
        CSVFormat formatoLectura = CSVFormat.DEFAULT.builder()
                .setDelimiter(';')
                .setHeader()
                .setSkipHeaderRecord(true)
                .get();
        try (CSVParser parser = CSVParser.parse(contenido.substring(1), formatoLectura)) {
            CSVRecord fila = parser.getRecords().get(0);
            assertThat(fila.get("Cliente")).isEqualTo("'=2+2");
            assertThat(fila.get("Producto")).isEqualTo("Pan; \"especial\"");
            assertThat(fila.get("Cantidad")).isEqualTo("2");
            assertThat(fila.get("Subtotal")).isEqualTo("5.00");
        }
    }
}
