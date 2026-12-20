package com.grupob.banquito.reportes.clientes.internal;

import com.grupob.banquito.recaudacion.grpc.PeticionPeriodoCobro;
import com.grupob.banquito.recaudacion.grpc.RecaudacionGrpcGrpc;
import com.grupob.banquito.reportes.clientes.ServicioNoDisponibleException;
import com.grupob.banquito.reportes.clientes.ServicioRecaudacion;
import com.grupob.banquito.reportes.clientes.TotalesCobro;
import io.grpc.StatusRuntimeException;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.context.annotation.Profile;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.stereotype.Service;

@Service
@Profile("!simulado")
class ServicioRecaudacionGrpc implements ServicioRecaudacion {

    private final RecaudacionGrpcGrpc.RecaudacionGrpcBlockingStub stub;
    private final PlazoGrpc plazo;

    ServicioRecaudacionGrpc(GrpcChannelFactory canales, PlazoGrpc plazo) {
        this.stub = RecaudacionGrpcGrpc.newBlockingStub(canales.createChannel("recaudacion"));
        this.plazo = plazo;
    }

    @Override
    public TotalesCobro totales(LocalDate fechaDesde, LocalDate fechaHasta) {
        try {
            var r = plazo.aplicar(stub).consultarEfectividadCobro(PeticionPeriodoCobro.newBuilder()
                    .setFechaDesde(fechaDesde.toString()).setFechaHasta(fechaHasta.toString()).build());
            return new TotalesCobro(fechaDesde, fechaHasta, r.getOrdenesDebito(), r.getOrdenesCompletadas(),
                    r.getOrdenesParciales(), r.getOrdenesSinFondos(), r.getOrdenesFallidas(),
                    new BigDecimal(r.getMontoExigibleDebito()), new BigDecimal(r.getMontoCobradoDebito()),
                    r.getRegistrosRecaudacion(), r.getRegistrosAceptados(), new BigDecimal(r.getMontoRecaudacion()));
        } catch (StatusRuntimeException excepcion) {
            throw new ServicioNoDisponibleException("Recaudación y Cobro", excepcion);
        }
    }
}
