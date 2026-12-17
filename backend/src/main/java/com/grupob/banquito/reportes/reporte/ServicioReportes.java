package com.grupob.banquito.reportes.reporte;

import java.time.LocalDate;

public interface ServicioReportes {

    ResultadoMorosidad morosidad(LocalDate fechaCorte);

    ResultadoComposicionCartera composicion(LocalDate fechaCorte);

    ResultadoSaludCartera salud(LocalDate fechaCorte);

    ResultadoRollRate rollRate(LocalDate fechaInicial, LocalDate fechaFinal);
}
