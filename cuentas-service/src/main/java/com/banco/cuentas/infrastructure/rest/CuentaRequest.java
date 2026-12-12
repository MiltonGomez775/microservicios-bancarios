package com.banco.cuentas.infrastructure.rest;

import com.banco.cuentas.domain.model.TipoCuenta;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.util.UUID;

public record CuentaRequest(
        @NotNull @Pattern(regexp = "^[0-9]{6,20}$", message = "debe tener de 6 a 20 dígitos")
        String numeroCuenta,
        @NotNull UUID clienteId,
        @NotNull TipoCuenta tipo,
        @NotNull @DecimalMin("0.00") @Digits(integer = 12, fraction = 2) BigDecimal saldoInicial,
        @NotNull Boolean estado) {
}
