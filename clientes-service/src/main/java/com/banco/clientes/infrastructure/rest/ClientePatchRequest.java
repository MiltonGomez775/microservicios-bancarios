package com.banco.clientes.infrastructure.rest;

import com.banco.clientes.application.port.in.CambiosCliente;
import com.banco.clientes.domain.model.Genero;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Cuerpo de PATCH: solo se cambian los campos enviados. */
public record ClientePatchRequest(
        @Size(max = 100) @Pattern(regexp = Reglas.NOMBRE, message = Reglas.MENSAJE_NOMBRE)
        String nombre,
        Genero genero,
        @Min(0) @Max(120) Integer edad,
        @Pattern(regexp = Reglas.IDENTIFICACION, message = Reglas.MENSAJE_IDENTIFICACION)
        String identificacion,
        @Size(max = 200) @Pattern(regexp = Reglas.TEXTO, message = Reglas.MENSAJE_TEXTO)
        String direccion,
        @Pattern(regexp = Reglas.TELEFONO, message = Reglas.MENSAJE_TELEFONO)
        String telefono,
        @Size(min = 4, max = 64) String contrasena,
        Boolean estado) {

    CambiosCliente aCambios() {
        return new CambiosCliente(
                nombre, genero, edad, identificacion, direccion, telefono, contrasena, estado);
    }

    @Override
    public String toString() {
        return "ClientePatchRequest[contrasena=***]";
    }
}
