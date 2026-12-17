package com.grupob.banquito.reportes.clientes;

public record UsuarioIdentificado(String cedula, String nombre, String rol, boolean activo) {
}
