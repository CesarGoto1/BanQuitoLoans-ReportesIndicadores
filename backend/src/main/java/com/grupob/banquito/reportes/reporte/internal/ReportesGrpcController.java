package com.grupob.banquito.reportes.reporte.internal;

import com.grupob.banquito.reportes.clientes.ServicioNoDisponibleException;
import com.grupob.banquito.reportes.grpc.PeticionCorte;
import com.grupob.banquito.reportes.grpc.ReportesGrpcGrpc;
import com.grupob.banquito.reportes.grpc.RespuestaMorosidad;
import com.grupob.banquito.reportes.reporte.ResultadoMorosidad;
import com.grupob.banquito.reportes.reporte.ServicioReportes;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
class ReportesGrpcController extends ReportesGrpcGrpc.ReportesGrpcImplBase {

    private final ServicioReportes servicio;

    ReportesGrpcController(ServicioReportes servicio) {
        this.servicio = servicio;
    }

    @Override
    public void consultarMorosidad(PeticionCorte peticion, StreamObserver<RespuestaMorosidad> observador) {
        try {
            ResultadoMorosidad r = servicio.morosidad(LocalDate.parse(peticion.getFechaCorte()));
            observador.onNext(RespuestaMorosidad.newBuilder()
                    .setFechaCorte(r.fechaCorte().toString())
                    .setSaldoPorVencer(r.saldoPorVencer().toPlainString())
                    .setSaldoVencido(r.saldoVencido().toPlainString())
                    .setSaldoEnLitigio(r.saldoEnLitigio().toPlainString())
                    .setCarteraBruta(r.carteraBruta().toPlainString())
                    .setSaldoCastigado(r.saldoCastigado().toPlainString())
                    .setIndiceMorosidad(r.indiceMorosidad() == null ? "" : r.indiceMorosidad().toPlainString())
                    .build());
            observador.onCompleted();
        } catch (DateTimeParseException excepcion) {
            observador.onError(Status.INVALID_ARGUMENT.withDescription("La fecha de corte no es válida.").asRuntimeException());
        } catch (ServicioNoDisponibleException excepcion) {
            observador.onError(Status.UNAVAILABLE.withDescription(excepcion.getBody().getDetail()).asRuntimeException());
        } catch (IllegalStateException excepcion) {
            observador.onError(Status.FAILED_PRECONDITION.withDescription(excepcion.getMessage()).asRuntimeException());
        }
    }
}
