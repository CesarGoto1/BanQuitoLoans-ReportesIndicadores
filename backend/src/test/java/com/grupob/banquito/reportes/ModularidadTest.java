package com.grupob.banquito.reportes;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularidadTest {

    @Test
    void verificaLaEstructuraModular() {
        ApplicationModules.of(ReportesApplication.class).verify();
    }
}
