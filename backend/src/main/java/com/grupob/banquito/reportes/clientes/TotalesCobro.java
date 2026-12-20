package com.grupob.banquito.reportes.clientes;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TotalesCobro(
        LocalDate fechaDesde,
        LocalDate fechaHasta,
        int ordenesDebito,
        int ordenesCompletadas,
        int ordenesParciales,
        int ordenesSinFondos,
        int ordenesFallidas,
        BigDecimal montoExigibleDebito,
        BigDecimal montoCobradoDebito,
        int registrosRecaudacion,
        int registrosAceptados,
        BigDecimal montoRecaudacion) {
}
