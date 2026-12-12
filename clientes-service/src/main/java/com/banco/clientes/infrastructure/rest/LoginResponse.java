package com.banco.clientes.infrastructure.rest;

public record LoginResponse(String accessToken, String tipo, long expiraEnSegundos) {
}
