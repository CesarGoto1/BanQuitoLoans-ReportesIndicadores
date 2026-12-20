package com.grupob.banquito.reportes.reporte;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ResultadoEfectividadCobro(
        LocalDate fechaDesde,
        LocalDate fechaHasta,
        Debito debito,
        Recaudacion recaudacion,
        BigDecimal montoTotalCobrado) {

    public record Debito(int ordenes, int completadas, int parciales, int sinFondos, int fallidas,
            BigDecimal montoExigible, BigDecimal montoCobrado, BigDecimal porcentajeMontoCobrado,
            BigDecimal porcentajeOrdenesCompletadas) {
    }

    public record Recaudacion(int registros, int aceptados, BigDecimal porcentajeAceptados, BigDecimal montoRecaudado) {
    }
}
