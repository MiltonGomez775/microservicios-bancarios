package com.banco.cuentas.domain.exception;

public class MovimientoNoEncontradoException extends RuntimeException {

    public MovimientoNoEncontradoException() {
        super("No existe el movimiento");
    }
}
