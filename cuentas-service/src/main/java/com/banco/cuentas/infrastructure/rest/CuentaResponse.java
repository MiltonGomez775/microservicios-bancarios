package com.banco.cuentas.infrastructure.rest;

import com.banco.cuentas.domain.model.Cuenta;
import com.banco.cuentas.domain.model.TipoCuenta;
import java.math.BigDecimal;
import java.util.UUID;

public record CuentaResponse(
        String numeroCuenta,
        UUID clienteId,
        TipoCuenta tipo,
        BigDecimal saldoInicial,
        BigDecimal saldoDisponible,
        boolean estado) {

    static CuentaResponse de(Cuenta cuenta) {
        return new CuentaResponse(cuenta.getNumeroCuenta(), cuenta.getClienteId(), cuenta.getTipo(),
                cuenta.getSaldoInicial(), cuenta.getSaldoDisponible(), cuenta.isEstado());
    }
}
