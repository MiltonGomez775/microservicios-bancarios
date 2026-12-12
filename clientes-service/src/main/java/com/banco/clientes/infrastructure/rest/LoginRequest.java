package com.banco.clientes.infrastructure.rest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank @Size(max = 50) String usuario,
        @NotBlank @Size(max = 64) String contrasena) {

    @Override
    public String toString() {
        return "LoginRequest[contrasena=***]";
    }
}
