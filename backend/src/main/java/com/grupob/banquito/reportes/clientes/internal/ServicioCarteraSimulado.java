package com.grupob.banquito.reportes.clientes.internal;

import com.grupob.banquito.reportes.clientes.FotografiaCartera;
import com.grupob.banquito.reportes.clientes.OperacionFotografia;
import com.grupob.banquito.reportes.clientes.ServicioCartera;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("simulado")
class ServicioCarteraSimulado implements ServicioCartera {

    @Override
    public FotografiaCartera fotografia(LocalDate fechaCorte) {
        boolean avanzado = fechaCorte.isAfter(LocalDate.of(2026, 10, 31));
        return new FotografiaCartera(true, List.of(
                operacion(1, 1, "AL_DIA", "POR_VENCER", 0, "2000.00", "20.00", "2500.00", 12, "FRANCES"),
                operacion(2, 2, avanzado ? "MORA_1" : "AL_DIA", avanzado ? "VENCIDA" : "POR_VENCER",
                        avanzado ? 15 : 0, "8000.00", avanzado ? "400.00" : "80.00", "9000.00", 36, "ALEMAN"),
                operacion(3, 1, "AL_DIA", "POR_VENCER", 0, "500.00", "5.00", "600.00", 6, "FRANCES"),
                operacion(4, 3, avanzado ? "MORA_2" : "MORA_1", "VENCIDA", avanzado ? 95 : 40,
                        "12000.00", avanzado ? "6000.00" : "1200.00", "15000.00", 60, "FRANCES")));
    }

    private OperacionFotografia operacion(int id, int cliente, String tramo, String estado, int dias, String saldo,
                                          String provision, String original, int plazo, String sistema) {
        return new OperacionFotografia(id, cliente, tramo, estado, dias, new BigDecimal(saldo),
                new BigDecimal(provision), new BigDecimal(original), plazo, sistema);
    }
}
