package com.grupob.banquito.reportes.clientes.internal;

import com.grupob.banquito.reportes.clientes.ServicioRecaudacion;
import com.grupob.banquito.reportes.clientes.TotalesCobro;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("simulado")
class ServicioRecaudacionSimulado implements ServicioRecaudacion {

    @Override
    public TotalesCobro totales(LocalDate fechaDesde, LocalDate fechaHasta) {
        return new TotalesCobro(fechaDesde, fechaHasta, 3, 1, 1, 1, 0, new BigDecimal("2734.32"),
                new BigDecimal("1622.88"), 4, 3, new BigDecimal("1500.00"));
    }
}
