package com.banco.cuentas.domain.exception;

/**
 * F3: un retiro o una corrección dejaría la cuenta con saldo negativo.
 * La capa REST la traduce a HTTP 422.
 */
public class SaldoNoDisponibleException extends RuntimeException {

    public SaldoNoDisponibleException() {
        super("Saldo no disponible");
    }
}
