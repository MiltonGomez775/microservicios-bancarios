package com.banco.cuentas.domain.exception;

public class CuentaNoEncontradaException extends RuntimeException {

    public CuentaNoEncontradaException(String numeroCuenta) {
        super("No existe la cuenta " + numeroCuenta);
    }
}
