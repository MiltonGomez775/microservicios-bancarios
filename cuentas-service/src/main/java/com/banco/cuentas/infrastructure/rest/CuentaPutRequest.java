package com.banco.cuentas.infrastructure.rest;

import com.banco.cuentas.domain.model.TipoCuenta;
import jakarta.validation.constraints.NotNull;

/** Número, dueño y saldos no se editan: el saldo solo cambia con movimientos. */
public record CuentaPutRequest(@NotNull TipoCuenta tipo, @NotNull Boolean estado) {
}
