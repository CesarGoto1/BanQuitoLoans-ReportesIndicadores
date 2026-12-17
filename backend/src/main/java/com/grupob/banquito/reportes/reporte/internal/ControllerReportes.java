package com.grupob.banquito.reportes.reporte.internal;

import com.grupob.banquito.reportes.reporte.ResultadoComposicionCartera;
import com.grupob.banquito.reportes.reporte.ResultadoMorosidad;
import com.grupob.banquito.reportes.reporte.ResultadoRollRate;
import com.grupob.banquito.reportes.reporte.ResultadoSaludCartera;
import com.grupob.banquito.reportes.reporte.ServicioReportes;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analista/reportes")
class ControllerReportes {

    private final ServicioReportes servicio;

    ControllerReportes(ServicioReportes servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/morosidad")
    ResultadoMorosidad morosidad(@RequestParam("fechaCorte") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return servicio.morosidad(fecha);
    }

    @GetMapping({"/composicion", "/provisiones"})
    ResultadoComposicionCartera composicion(@RequestParam("fechaCorte") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return servicio.composicion(fecha);
    }

    @GetMapping("/salud")
    ResultadoSaludCartera salud(@RequestParam("fechaCorte") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return servicio.salud(fecha);
    }

    @GetMapping("/roll-rate")
    ResultadoRollRate rollRate(
            @RequestParam("fechaInicial") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicial,
            @RequestParam("fechaFinal") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return servicio.rollRate(inicial, fin);
    }
}
