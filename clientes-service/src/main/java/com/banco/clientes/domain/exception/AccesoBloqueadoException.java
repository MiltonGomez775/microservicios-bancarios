package com.banco.clientes.domain.exception;

public class AccesoBloqueadoException extends RuntimeException {

    public AccesoBloqueadoException() {
        super("Demasiados intentos fallidos; espera unos minutos");
    }
}
