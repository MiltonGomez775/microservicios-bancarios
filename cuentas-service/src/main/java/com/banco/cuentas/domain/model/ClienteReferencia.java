package com.banco.cuentas.domain.model;

import java.util.UUID;

/** Copia local de lo que este servicio necesita saber de un cliente. */
public record ClienteReferencia(UUID clienteId, String nombre, boolean estado, long version) {

    /** Descarta eventos repetidos o atrasados. */
    public boolean esMasRecienteQue(ClienteReferencia otra) {
        return version > otra.version;
    }
}
