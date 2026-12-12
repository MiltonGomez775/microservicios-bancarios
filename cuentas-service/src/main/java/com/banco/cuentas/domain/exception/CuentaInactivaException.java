package com.banco.cuentas.domain.exception;

public class CuentaInactivaException extends RuntimeException {

    public CuentaInactivaException() {
        super("La cuenta está inactiva");
    }
}
