package com.banco.clientes.domain.exception;

import java.util.UUID;

public class ClienteNoEncontradoException extends RuntimeException {

    public ClienteNoEncontradoException(UUID clienteId) {
        super("No existe el cliente " + clienteId);
    }
}
