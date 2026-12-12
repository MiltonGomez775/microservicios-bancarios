package com.banco.cuentas.domain.exception;

public class CuentaDuplicadaException extends RuntimeException {

    public CuentaDuplicadaException() {
        super("Ya existe una cuenta con ese número");
    }
}
