package com.grupob.banquito.reportes.clientes;

import java.math.BigDecimal;

public record TramoConfigurado(String codigo, int diasDesde, Integer diasHasta, BigDecimal porcentajeProvision) {
}
