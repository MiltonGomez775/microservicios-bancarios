package com.banco.cuentas.application.port.in;

import java.time.LocalDate;
import java.util.UUID;

public interface GenerarEstadoCuenta {

    EstadoCuenta generar(UUID clienteId, LocalDate desde, LocalDate hasta, Solicitante solicitante);
}
