package com.grupob.banquito.reportes.reporte.internal;

import com.grupob.banquito.reportes.clientes.ServicioRecaudacion;
import com.grupob.banquito.reportes.clientes.TotalesCobro;
import com.grupob.banquito.reportes.reporte.ResultadoEfectividadCobro;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/analista/reportes")
class ControllerEfectividadCobro {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final ServicioRecaudacion recaudacion;

    ControllerEfectividadCobro(ServicioRecaudacion recaudacion) {
        this.recaudacion = recaudacion;
    }

    @GetMapping("/efectividad-cobro")
    ResultadoEfectividadCobro efectividad(
            @RequestParam("fechaDesde") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam("fechaHasta") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        if (hasta.isBefore(desde)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha final no puede ser anterior a la inicial.");
        }
        TotalesCobro t = recaudacion.totales(desde, hasta);
        var debito = new ResultadoEfectividadCobro.Debito(t.ordenesDebito(), t.ordenesCompletadas(), t.ordenesParciales(),
                t.ordenesSinFondos(), t.ordenesFallidas(), t.montoExigibleDebito(), t.montoCobradoDebito(),
                porcentaje(t.montoCobradoDebito(), t.montoExigibleDebito()),
                porcentaje(BigDecimal.valueOf(t.ordenesCompletadas()), BigDecimal.valueOf(t.ordenesDebito())));
        var archivo = new ResultadoEfectividadCobro.Recaudacion(t.registrosRecaudacion(), t.registrosAceptados(),
                porcentaje(BigDecimal.valueOf(t.registrosAceptados()), BigDecimal.valueOf(t.registrosRecaudacion())),
                t.montoRecaudacion());
        return new ResultadoEfectividadCobro(desde, hasta, debito, archivo, t.montoCobradoDebito().add(t.montoRecaudacion()));
    }

    private static BigDecimal porcentaje(BigDecimal parte, BigDecimal total) {
        if (total.signum() == 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return parte.multiply(CIEN).divide(total, 2, RoundingMode.HALF_UP);
    }
}
