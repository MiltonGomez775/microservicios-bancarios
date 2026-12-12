package com.banco.clientes.infrastructure.rest;

import com.banco.clientes.application.port.in.ComandoCliente;
import com.banco.clientes.domain.model.DatosPersona;
import com.banco.clientes.domain.model.Genero;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Cuerpo de POST y PUT: todos los campos son obligatorios. */
public record ClienteRequest(
        @NotBlank @Size(max = 100) @Pattern(regexp = Reglas.NOMBRE, message = Reglas.MENSAJE_NOMBRE)
        String nombre,
        @NotNull Genero genero,
        @NotNull @Min(0) @Max(120) Integer edad,
        @NotBlank @Pattern(regexp = Reglas.IDENTIFICACION, message = Reglas.MENSAJE_IDENTIFICACION)
        String identificacion,
        @NotBlank @Size(max = 200) @Pattern(regexp = Reglas.TEXTO, message = Reglas.MENSAJE_TEXTO)
        String direccion,
        @NotBlank @Pattern(regexp = Reglas.TELEFONO, message = Reglas.MENSAJE_TELEFONO)
        String telefono,
        @NotBlank @Size(min = 4, max = 64) String contrasena,
        @NotNull Boolean estado) {

    ComandoCliente aComando() {
        DatosPersona datos = new DatosPersona(nombre, genero, edad, identificacion, direccion, telefono);
        return new ComandoCliente(datos, contrasena, estado);
    }

    @Override
    public String toString() {
        return "ClienteRequest[contrasena=***]";
    }
}
