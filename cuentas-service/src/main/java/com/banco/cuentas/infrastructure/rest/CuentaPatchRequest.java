package com.banco.cuentas.infrastructure.rest;

import com.banco.cuentas.domain.model.TipoCuenta;

public record CuentaPatchRequest(TipoCuenta tipo, Boolean estado) {
}
