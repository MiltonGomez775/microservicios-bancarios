package com.banco.cuentas.infrastructure.messaging;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Copia propia del contrato: los servicios no comparten clases. */
public record ClienteEvento(
        UUID eventoId,
        UUID clienteId,
        String nombre,
        boolean estado,
        long version,
        OffsetDateTime ocurridoEn) {
}
