package com.banco.cuentas.domain.exception;

public class MovimientoNoModificableException extends RuntimeException {

    public MovimientoNoModificableException() {
        super("Solo se puede corregir el último movimiento de la cuenta");
    }
}
