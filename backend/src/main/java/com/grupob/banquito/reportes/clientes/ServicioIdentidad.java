package com.grupob.banquito.reportes.clientes;

import java.util.Optional;

public interface ServicioIdentidad {

    Optional<UsuarioIdentificado> validar(String cedula);
}
