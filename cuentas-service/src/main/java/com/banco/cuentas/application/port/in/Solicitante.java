package com.banco.cuentas.application.port.in;

import java.util.UUID;

/** Quién hace la consulta. Un cliente solo ve sus cuentas. */
public record Solicitante(boolean administrador, UUID clienteId) {

    public static Solicitante admin() {
        return new Solicitante(true, null);
    }

    public static Solicitante cliente(UUID clienteId) {
        return new Solicitante(false, clienteId);
    }
}
