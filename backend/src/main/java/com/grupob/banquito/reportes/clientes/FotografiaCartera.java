package com.grupob.banquito.reportes.clientes;

import java.util.List;

public record FotografiaCartera(boolean confirmada, List<OperacionFotografia> operaciones) {
}
