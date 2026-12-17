package com.grupob.banquito.reportes.clientes.internal;

import com.grupob.banquito.reportes.clientes.ServicioNoDisponibleException;
import com.grupob.banquito.reportes.clientes.ServicioTramos;
import com.grupob.banquito.reportes.clientes.TramoConfigurado;
import com.grupob.banquito.parametrizacion.grpc.ParametrizacionGrpcGrpc;
import com.grupob.banquito.parametrizacion.grpc.PeticionListarTramosCartera;
import io.grpc.StatusRuntimeException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.stereotype.Service;

@Service
class ServicioTramosGrpc implements ServicioTramos {

    private final ParametrizacionGrpcGrpc.ParametrizacionGrpcBlockingStub stub;
    private final PlazoGrpc plazo;

    ServicioTramosGrpc(GrpcChannelFactory canales, PlazoGrpc plazo) {
        this.stub = ParametrizacionGrpcGrpc.newBlockingStub(canales.createChannel("parametrizacion"));
        this.plazo = plazo;
    }

    @Override
    public List<TramoConfigurado> tramosVigentes(LocalDate fecha) {
        try {
            return plazo.aplicar(stub).listarTramosCartera(PeticionListarTramosCartera.newBuilder()
                            .setFecha(fecha.toString()).build())
                    .getTramosCarteraList().stream()
                    .map(t -> new TramoConfigurado(t.getCodigo(), t.getDiasDesde(),
                            t.hasDiasHasta() ? t.getDiasHasta() : null, new BigDecimal(t.getPorcentajeProvision())))
                    .toList();
        } catch (StatusRuntimeException excepcion) {
            throw new ServicioNoDisponibleException("Parametrización", excepcion);
        }
    }
}
