package com.banco.cuentas.infrastructure.rest;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CorreccionRequest(
        @NotNull @Digits(integer = 12, fraction = 2) BigDecimal valor) {
}
