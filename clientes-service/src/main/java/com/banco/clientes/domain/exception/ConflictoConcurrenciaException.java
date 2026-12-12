package com.banco.clientes.domain.exception;

public class ConflictoConcurrenciaException extends RuntimeException {

    public ConflictoConcurrenciaException() {
        super("El cliente fue modificado por otra petición; vuelve a intentarlo");
    }
}
