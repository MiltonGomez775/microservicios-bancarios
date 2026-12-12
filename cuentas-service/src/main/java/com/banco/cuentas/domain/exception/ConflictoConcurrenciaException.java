package com.banco.cuentas.domain.exception;

public class ConflictoConcurrenciaException extends RuntimeException {

    public ConflictoConcurrenciaException() {
        super("El registro fue modificado por otra petición; vuelve a intentarlo");
    }
}
