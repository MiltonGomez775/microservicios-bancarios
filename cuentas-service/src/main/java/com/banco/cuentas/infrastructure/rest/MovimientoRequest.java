package com.banco.cuentas.infrastructure.rest;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Valor positivo deposita, negativo retira. La fecha es opcional. */
public record MovimientoRequest(
        @NotNull @Pattern(regexp = "^[0-9]{6,20}$", message = "debe tener de 6 a 20 dígitos")
        String numeroCuenta,
        @NotNull @Digits(integer = 12, fraction = 2) BigDecimal valor,
        OffsetDateTime fecha) {
}
