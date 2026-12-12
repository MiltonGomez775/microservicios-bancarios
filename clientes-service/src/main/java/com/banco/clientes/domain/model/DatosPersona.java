package com.banco.clientes.domain.model;

/** Datos personales que puede editar quien administra clientes. */
public record DatosPersona(
        String nombre,
        Genero genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono) {
}
