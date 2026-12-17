package com.grupob.banquito.reportes.clientes;

import java.time.LocalDate;
import java.util.List;

public interface ServicioTramos {

    List<TramoConfigurado> tramosVigentes(LocalDate fecha);
}
