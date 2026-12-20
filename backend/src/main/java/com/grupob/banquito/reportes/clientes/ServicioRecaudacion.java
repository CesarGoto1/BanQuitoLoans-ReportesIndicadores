package com.grupob.banquito.reportes.clientes;

import java.time.LocalDate;

public interface ServicioRecaudacion {

    TotalesCobro totales(LocalDate fechaDesde, LocalDate fechaHasta);
}
