package com.banco.clientes.application.port.in;

import com.banco.clientes.domain.model.Genero;

/** Actualización parcial: un campo nulo significa "no cambiar". */
public record CambiosCliente(
        String nombre,
        Genero genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        String contrasena,
        Boolean estado) {

    @Override
    public String toString() {
        return "CambiosCliente[contrasena=***]";
    }
}
