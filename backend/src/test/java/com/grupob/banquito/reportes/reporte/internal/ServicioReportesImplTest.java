package com.grupob.banquito.reportes.reporte.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.grupob.banquito.reportes.clientes.FotografiaCartera;
import com.grupob.banquito.reportes.clientes.OperacionFotografia;
import com.grupob.banquito.reportes.clientes.ServicioCartera;
import com.grupob.banquito.reportes.clientes.ServicioTramos;
import com.grupob.banquito.reportes.clientes.TramoConfigurado;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ServicioReportesImplTest {

    private static final LocalDate INICIO = LocalDate.of(2026, 10, 31);
    private static final LocalDate FIN = LocalDate.of(2026, 11, 30);

    private final ServicioTramos tramos = fecha -> List.of(
            new TramoConfigurado("AL_DIA", 0, 0, new BigDecimal("0.01")),
            new TramoConfigurado("MORA_1", 1, 30, new BigDecimal("0.05")),
            new TramoConfigurado("MORA_2", 31, null, new BigDecimal("0.5")));

    private OperacionFotografia op(int id, int cliente, String tramo, String estado, String saldo, String provision,
                                   String original, int plazo, String sistema) {
        return new OperacionFotografia(id, cliente, tramo, estado, 0, new BigDecimal(saldo),
                new BigDecimal(provision), new BigDecimal(original), plazo, sistema);
    }

    private ServicioReportesImpl servicio(boolean confirmada) {
        ServicioCartera cartera = fecha -> new FotografiaCartera(confirmada, fecha.equals(INICIO)
                ? List.of(op(1, 1, "AL_DIA", "POR_VENCER", "1000.00", "10.00", "1500.00", 12, "FRANCES"),
                op(2, 2, "AL_DIA", "POR_VENCER", "3000.00", "30.00", "4000.00", 24, "ALEMAN"))
                : List.of(op(1, 1, "AL_DIA", "POR_VENCER", "900.00", "9.00", "1500.00", 12, "FRANCES"),
                op(2, 2, "MORA_1", "VENCIDA", "2900.00", "145.00", "4000.00", 24, "ALEMAN")));
        return new ServicioReportesImpl(cartera, tramos);
    }

    @Test
    void calculaElIndiceDeMorosidad() {
        var morosidad = servicio(true).morosidad(FIN);

        assertThat(morosidad.saldoVencido()).isEqualByComparingTo("2900.00");
        assertThat(morosidad.carteraBruta()).isEqualByComparingTo("3800.00");
        assertThat(morosidad.indiceMorosidad()).isEqualByComparingTo("76.32");
    }

    @Test
    void laComposicionReparteElSaldoPorTramoYSumaCien() {
        var composicion = servicio(true).composicion(FIN);

        assertThat(composicion.tramos()).hasSize(3);
        assertThat(composicion.tramos().stream().map(t -> t.participacion()).reduce(BigDecimal.ZERO, BigDecimal::add))
                .isEqualByComparingTo("100.00");
        assertThat(composicion.provisionConstituida()).isEqualByComparingTo("154.00");
    }

    @Test
    void elRollRateUbicaLaOperacionQueEmpeoro() {
        var rollRate = servicio(true).rollRate(INICIO, FIN);

        var transiciones = rollRate.filas().getFirst().transiciones();
        assertThat(transiciones.get(0).cantidadOperaciones()).isEqualTo(1);
        assertThat(transiciones.get(1).cantidadOperaciones()).isEqualTo(1);
        assertThat(transiciones.get(1).porcentaje()).isEqualByComparingTo("75.00");
    }

    @Test
    void elRollRateExigeFotografiasConfirmadas() {
        assertThatThrownBy(() -> servicio(false).rollRate(INICIO, FIN))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("no confirmada");
    }

    @Test
    void losReportesDeUnaFechaSinFotografiaSeRechazan() {
        assertThatThrownBy(() -> servicio(false).morosidad(FIN))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("no confirmada");
        assertThatThrownBy(() -> servicio(false).composicion(FIN))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("no confirmada");
    }

    @Test
    void elRollRateExigeFechaInicialAnterior() {
        assertThatThrownBy(() -> servicio(true).rollRate(FIN, INICIO)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void laSaludCalculaConcentracionYDistribuciones() {
        var salud = servicio(true).salud(FIN);

        assertThat(salud.concentracion().cantidadClientes()).isEqualTo(2);
        assertThat(salud.porSistemaAmortizacion()).hasSize(2);
        assertThat(salud.provisionesCarteraBruta()).isEqualByComparingTo("154.00");
    }

    @Test
    void rechazaUnaOperacionEnUnTramoNoConfigurado() {
        ServicioCartera cartera = fecha -> new FotografiaCartera(true,
                List.of(op(1, 1, "XX", "POR_VENCER", "100.00", "1.00", "500.00", 12, "FRANCES")));

        assertThatThrownBy(() -> new ServicioReportesImpl(cartera, tramos).morosidad(FIN))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("tramo no configurado");
    }
}
