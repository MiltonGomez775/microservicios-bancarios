package com.banco.clientes.infrastructure.rest;

import com.banco.clientes.domain.model.Cliente;
import com.banco.clientes.domain.model.Genero;
import java.util.UUID;

/** Nunca expone la contraseña ni el identificador interno de la base de datos. */
public record ClienteResponse(
        UUID clienteId,
        String nombre,
        Genero genero,
        int edad,
        String identificacion,
        String direccion,
        String telefono,
        boolean estado) {

    static ClienteResponse de(Cliente cliente) {
        return new ClienteResponse(
                cliente.getClienteId(), cliente.getNombre(), cliente.getGenero(), cliente.getEdad(),
                cliente.getIdentificacion(), cliente.getDireccion(), cliente.getTelefono(),
                cliente.isEstado());
    }
}
