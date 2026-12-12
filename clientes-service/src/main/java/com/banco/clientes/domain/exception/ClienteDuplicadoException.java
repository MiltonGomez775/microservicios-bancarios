package com.banco.clientes.domain.exception;

public class ClienteDuplicadoException extends RuntimeException {

    public ClienteDuplicadoException() {
        super("Ya existe un cliente con esa identificación");
    }
}
