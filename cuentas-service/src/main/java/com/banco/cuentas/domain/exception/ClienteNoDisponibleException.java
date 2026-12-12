package com.banco.cuentas.domain.exception;

public class ClienteNoDisponibleException extends RuntimeException {

    public ClienteNoDisponibleException() {
        super("El cliente no existe o está inactivo");
    }
}
