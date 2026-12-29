package com.grupob.banquito.reportes.clientes.internal;

import com.grupob.banquito.reportes.clientes.FotografiaCartera;
import com.grupob.banquito.reportes.clientes.OperacionFotografia;
import com.grupob.banquito.reportes.clientes.ServicioCartera;
import com.grupob.banquito.reportes.clientes.ServicioNoDisponibleException;
import com.grupob.banquito.gestioncartera.grpc.GestionCarteraGrpcGrpc;
import com.grupob.banquito.gestioncartera.grpc.PeticionFotografiaCartera;
import io.grpc.StatusRuntimeException;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.context.annotation.Profile;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.stereotype.Service;

@Service
@Profile("!simulado")
class ServicioCarteraGrpc implements ServicioCartera {

    private final GestionCarteraGrpcGrpc.GestionCarteraGrpcBlockingStub stub;
    private final PlazoGrpc plazo;

    ServicioCarteraGrpc(GrpcChannelFactory canales, PlazoGrpc plazo) {
        this.stub = GestionCarteraGrpcGrpc.newBlockingStub(canales.createChannel("cartera"));
        this.plazo = plazo;
    }

    @Override
    public FotografiaCartera fotografia(LocalDate fechaCorte) {
        try {
            var respuesta = plazo.aplicar(stub).consultarFotografiaCartera(
                    PeticionFotografiaCartera.newBuilder().setFechaCorte(fechaCorte.toString()).build());
            return new FotografiaCartera(respuesta.getConfirmada(), respuesta.getOperacionesList().stream()
                    .map(o -> new OperacionFotografia(o.getIdOperacion(), o.getIdCliente(), o.getCodigoTramo(),
                            o.getEstadoCartera(), o.getDiasMora(), new BigDecimal(o.getSaldoCapital()),
                            new BigDecimal(o.getValorProvision()), new BigDecimal(o.getMontoOriginal()),
                            o.getPlazoMeses(), o.getSistemaAmortizacion()))
                    .toList());
        } catch (StatusRuntimeException excepcion) {
            throw new ServicioNoDisponibleException("Gestión de Cartera", excepcion);
        }
    }
}
