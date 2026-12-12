package com.banco.cuentas.domain.model;

import java.math.BigDecimal;

public enum TipoMovimiento {
    DEPOSITO,
    RETIRO;

    /** El signo del valor define el tipo: positivo deposita, negativo retira. */
    public static TipoMovimiento de(BigDecimal valor) {
        return valor.signum() > 0 ? DEPOSITO : RETIRO;
    }
}
