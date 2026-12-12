package com.banco.clientes.application.port.out;

public record Token(String valor, long expiraEnSegundos) {

    @Override
    public String toString() {
        return "Token[valor=***]";
    }
}
