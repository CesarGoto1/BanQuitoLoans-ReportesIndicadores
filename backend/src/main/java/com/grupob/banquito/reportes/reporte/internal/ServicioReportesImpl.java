package com.grupob.banquito.reportes.reporte.internal;

import com.grupob.banquito.reportes.clientes.FotografiaCartera;
import com.grupob.banquito.reportes.clientes.OperacionFotografia;
import com.grupob.banquito.reportes.clientes.ServicioCartera;
import com.grupob.banquito.reportes.clientes.ServicioTramos;
import com.grupob.banquito.reportes.clientes.TramoConfigurado;
import com.grupob.banquito.reportes.reporte.CorteCartera;
import com.grupob.banquito.reportes.reporte.DatosOperacionReporte;
import com.grupob.banquito.reportes.reporte.EstadoCartera;
import com.grupob.banquito.reportes.reporte.MetodoAmortizacion;
import com.grupob.banquito.reportes.reporte.ResultadoComposicionCartera;
import com.grupob.banquito.reportes.reporte.ResultadoMorosidad;
import com.grupob.banquito.reportes.reporte.ResultadoRollRate;
import com.grupob.banquito.reportes.reporte.ResultadoSaludCartera;
import com.grupob.banquito.reportes.reporte.ServicioReportes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
class ServicioReportesImpl implements ServicioReportes {

    private final ServicioCartera cartera;
    private final ServicioTramos tramos;

    ServicioReportesImpl(ServicioCartera cartera, ServicioTramos tramos) {
        this.cartera = cartera;
        this.tramos = tramos;
    }

    @Override
    public ResultadoMorosidad morosidad(LocalDate fechaCorte) {
        return calcularMorosidad(corte(fechaCorte, false).corte());
    }

    @Override
    public ResultadoComposicionCartera composicion(LocalDate fechaCorte) {
        return calcularComposicion(corte(fechaCorte, false).corte());
    }

    @Override
    public ResultadoSaludCartera salud(LocalDate fechaCorte) {
        CorteConDatos datos = corte(fechaCorte, false);
        ResultadoMorosidad morosidad = calcularMorosidad(datos.corte());
        return new CalculadoraSaludCartera().calcular(datos.corte(), datos.datos(), morosidad,
                new CalculadoraConcentracion().calcular(datos.corte(), datos.datos()));
    }

    @Override
    public ResultadoRollRate rollRate(LocalDate fechaInicial, LocalDate fechaFinal) {
        if (fechaInicial == null || fechaFinal == null) {
            throw new IllegalArgumentException("Las fechas de corte son obligatorias.");
        }
        if (!fechaInicial.isBefore(fechaFinal)) {
            throw new IllegalArgumentException("La fecha inicial debe ser anterior a la fecha final.");
        }
        return new CalculadoraRollRate().calcular(corte(fechaInicial, true).corte(), corte(fechaFinal, true).corte());
    }

    private CorteConDatos corte(LocalDate fecha, boolean exigirConfirmada) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de corte es obligatoria.");
        }
        FotografiaCartera foto = cartera.fotografia(fecha);
        if (exigirConfirmada && (!foto.confirmada() || foto.operaciones().isEmpty())) {
            throw new IllegalStateException("Fotografía no confirmada para " + fecha
                    + ". El cierre del día debe estar completado y la fotografía generada.");
        }
        List<TramoConfigurado> configurados = tramos.tramosVigentes(fecha).stream()
                .sorted(Comparator.comparingInt(TramoConfigurado::diasDesde)).toList();
        if (configurados.isEmpty()) {
            throw new IllegalStateException("No hay tramos de cartera vigentes para " + fecha + ".");
        }
        Map<String, Integer> idPorCodigo = new HashMap<>();
        for (int i = 0; i < configurados.size(); i++) {
            idPorCodigo.put(configurados.get(i).codigo(), i + 1);
        }
        Map<Integer, EstadoCartera> estadoPorTramo = new HashMap<>();
        List<CorteCartera.Operacion> operaciones = new ArrayList<>();
        List<DatosOperacionReporte> datos = new ArrayList<>();
        for (OperacionFotografia operacion : foto.operaciones()) {
            Integer idTramo = idPorCodigo.get(operacion.codigoTramo());
            if (idTramo == null) {
                throw new IllegalStateException("La operación " + operacion.idOperacion()
                        + " está en un tramo no configurado: " + operacion.codigoTramo() + ".");
            }
            EstadoCartera estado = estado(operacion.estadoCartera());
            estadoPorTramo.putIfAbsent(idTramo, estado);
            operaciones.add(new CorteCartera.Operacion(operacion.idOperacion(), idTramo, estado,
                    operacion.saldoCapital(), operacion.valorProvision()));
            datos.add(new DatosOperacionReporte(operacion.idOperacion(), operacion.idCliente(),
                    operacion.montoOriginal(), operacion.plazoMeses(), metodo(operacion.sistemaAmortizacion())));
        }
        List<CorteCartera.Tramo> definicion = new ArrayList<>();
        for (int i = 0; i < configurados.size(); i++) {
            TramoConfigurado tramo = configurados.get(i);
            EstadoCartera estado = estadoPorTramo.getOrDefault(i + 1,
                    tramo.diasDesde() == 0 ? EstadoCartera.POR_VENCER : EstadoCartera.VENCIDA);
            definicion.add(new CorteCartera.Tramo(i + 1, i + 1, tramo.diasDesde(), tramo.diasHasta(), estado,
                    proporcion(tramo.porcentajeProvision())));
        }
        CorteCartera corte = new CorteCartera(fecha, operaciones, definicion);
        CalculosCartera.validar(corte);
        return new CorteConDatos(corte, datos);
    }

    private BigDecimal proporcion(BigDecimal porcentaje) {
        return porcentaje.compareTo(BigDecimal.ONE) > 0 ? porcentaje.movePointLeft(2) : porcentaje;
    }

    private EstadoCartera estado(String valor) {
        try {
            return EstadoCartera.valueOf(valor);
        } catch (IllegalArgumentException | NullPointerException excepcion) {
            throw new IllegalStateException("Estado de cartera desconocido: " + valor + ".");
        }
    }

    private MetodoAmortizacion metodo(String valor) {
        try {
            return MetodoAmortizacion.valueOf(valor);
        } catch (IllegalArgumentException | NullPointerException excepcion) {
            throw new IllegalStateException("Sistema de amortización desconocido: " + valor + ".");
        }
    }

    ResultadoMorosidad calcularMorosidad(CorteCartera corte) {
        CalculosCartera.validar(corte);
        Map<EstadoCartera, BigDecimal> saldos = new EnumMap<>(EstadoCartera.class);
        for (CorteCartera.Operacion operacion : corte.operaciones()) {
            saldos.merge(operacion.estadoCartera(), operacion.saldoCapital(), BigDecimal::add);
        }
        BigDecimal porVencer = saldos.getOrDefault(EstadoCartera.POR_VENCER, CalculosCartera.CERO);
        BigDecimal vencida = saldos.getOrDefault(EstadoCartera.VENCIDA, CalculosCartera.CERO);
        BigDecimal litigio = saldos.getOrDefault(EstadoCartera.EN_LITIGIO, CalculosCartera.CERO);
        BigDecimal castigada = saldos.getOrDefault(EstadoCartera.CASTIGADA, CalculosCartera.CERO);
        BigDecimal bruta = porVencer.add(vencida).add(litigio);
        return new ResultadoMorosidad(corte.fechaCorte(), porVencer, vencida, litigio, bruta, castigada,
                CalculosCartera.porcentaje(vencida.add(litigio), bruta));
    }

    ResultadoComposicionCartera calcularComposicion(CorteCartera corte) {
        CalculosCartera.validar(corte);
        List<CorteCartera.Tramo> ordenados = CalculosCartera.tramosOrdenados(corte);
        Map<Integer, List<CorteCartera.Operacion>> porTramo = corte.operaciones().stream()
                .collect(Collectors.groupingBy(CorteCartera.Operacion::idTramo));
        List<BigDecimal> saldos = ordenados.stream().map(tramo ->
                CalculosCartera.saldo(porTramo.getOrDefault(tramo.idTramo(), List.of()))).toList();
        List<BigDecimal> participaciones = CalculosCartera.participaciones(saldos);
        List<ResultadoComposicionCartera.DetalleTramo> detalles = new ArrayList<>();
        for (int i = 0; i < ordenados.size(); i++) {
            CorteCartera.Tramo tramo = ordenados.get(i);
            List<CorteCartera.Operacion> operaciones = porTramo.getOrDefault(tramo.idTramo(), List.of());
            detalles.add(new ResultadoComposicionCartera.DetalleTramo(tramo, operaciones.size(), saldos.get(i),
                    participaciones.get(i), CalculosCartera.provision(operaciones)));
        }
        return new ResultadoComposicionCartera(corte.fechaCorte(), detalles, corte.operaciones().size(),
                CalculosCartera.saldo(corte.operaciones()), CalculosCartera.provision(corte.operaciones()));
    }

    private record CorteConDatos(CorteCartera corte, List<DatosOperacionReporte> datos) {
    }
}
