package com.grupob.banquito.reportes.clientes;

import java.math.BigDecimal;

public record OperacionFotografia(Integer idOperacion, Integer idCliente, String codigoTramo, String estadoCartera,
                                  int diasMora, BigDecimal saldoCapital, BigDecimal valorProvision,
                                  BigDecimal montoOriginal, Integer plazoMeses, String sistemaAmortizacion) {
}
