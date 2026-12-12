package com.banco.clientes.application.port.in;

import com.banco.clientes.domain.model.DatosPersona;

/** Datos completos para crear o reemplazar un cliente. */
public record ComandoCliente(DatosPersona datos, String contrasena, boolean estado) {

    @Override
    public String toString() {
        return "ComandoCliente[contrasena=***]";
    }
}
