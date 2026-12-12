package com.banco.clientes.infrastructure.messaging;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Contrato publicado en Kafka. Lleva lo mínimo: ni contraseña ni datos
 * personales que el otro servicio no necesita.
 */
public record ClienteEvento(
        UUID eventoId,
        UUID clienteId,
        String nombre,
        boolean estado,
        long version,
        OffsetDateTime ocurridoEn) {
}
