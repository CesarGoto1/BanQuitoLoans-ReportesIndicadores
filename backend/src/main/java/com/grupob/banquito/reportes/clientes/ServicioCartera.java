package com.grupob.banquito.reportes.clientes;

import java.time.LocalDate;

public interface ServicioCartera {

    FotografiaCartera fotografia(LocalDate fechaCorte);
}
