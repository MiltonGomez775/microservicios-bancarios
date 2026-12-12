package com.banco.cuentas.infrastructure.rest;

import com.banco.cuentas.domain.model.Movimiento;
import com.banco.cuentas.domain.model.TipoMovimiento;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

/** {@code valorOriginal} y {@code fechaModificacion} solo tienen dato si se corrigió. */
public record MovimientoResponse(
        UUID movimientoId,
        String numeroCuenta,
        OffsetDateTime fecha,
        TipoMovimiento tipo,
        BigDecimal valor,
        BigDecimal saldo,
        BigDecimal valorOriginal,
        OffsetDateTime fechaModificacion) {

    private static final ZoneId ECUADOR = ZoneId.of("America/Guayaquil");

    static MovimientoResponse de(Movimiento movimiento) {
        return new MovimientoResponse(movimiento.getMovimientoId(), movimiento.getNumeroCuenta(),
                enEcuador(movimiento.getFecha()), movimiento.getTipo(), movimiento.getValor(),
                movimiento.getSaldo(), movimiento.getValorOriginal(),
                enEcuador(movimiento.getFechaModificacion()));
    }

    private static OffsetDateTime enEcuador(OffsetDateTime fecha) {
        return fecha == null ? null : fecha.atZoneSameInstant(ECUADOR).toOffsetDateTime();
    }
}
