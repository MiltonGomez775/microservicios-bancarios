package com.banco.cuentas.domain.model;

import com.banco.cuentas.domain.exception.DatoInvalidoException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Importes en dólares: BigDecimal con dos decimales, nunca double. */
final class Dinero {

    private static final BigDecimal MAXIMO = new BigDecimal("999999999999.99");

    private Dinero() {
    }

    static BigDecimal normalizar(BigDecimal valor, String campo) {
        if (valor == null) {
            throw new DatoInvalidoException("El campo " + campo + " es obligatorio");
        }
        if (valor.stripTrailingZeros().scale() > 2) {
            throw new DatoInvalidoException("El campo " + campo + " admite como máximo 2 decimales");
        }
        if (valor.abs().compareTo(MAXIMO) > 0) {
            throw new DatoInvalidoException("El campo " + campo + " supera el máximo permitido");
        }
        return valor.setScale(2, RoundingMode.UNNECESSARY);
    }
}
