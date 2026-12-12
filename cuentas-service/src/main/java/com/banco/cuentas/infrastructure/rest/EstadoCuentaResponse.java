package com.banco.cuentas.infrastructure.rest;

import com.banco.cuentas.application.port.in.EstadoCuenta;
import com.banco.cuentas.domain.model.Movimiento;
import com.banco.cuentas.domain.model.TipoCuenta;
import com.banco.cuentas.domain.model.TipoMovimiento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

public record EstadoCuentaResponse(
        UUID clienteId,
        String cliente,
        LocalDate desde,
        LocalDate hasta,
        List<CuentaDetalle> cuentas) {

    private static final ZoneId ECUADOR = ZoneId.of("America/Guayaquil");

    public record CuentaDetalle(
            String numeroCuenta,
            TipoCuenta tipo,
            boolean estado,
            BigDecimal saldoInicial,
            BigDecimal saldoDisponible,
            List<MovimientoDetalle> movimientos) {
    }

    /** {@code saldoDisponible} es el saldo que quedó tras ese movimiento. */
    public record MovimientoDetalle(
            OffsetDateTime fecha,
            TipoMovimiento tipo,
            BigDecimal movimiento,
            BigDecimal saldoDisponible) {

        static MovimientoDetalle de(Movimiento movimiento) {
            return new MovimientoDetalle(
                    movimiento.getFecha().atZoneSameInstant(ECUADOR).toOffsetDateTime(),
                    movimiento.getTipo(), movimiento.getValor(), movimiento.getSaldo());
        }
    }

    static EstadoCuentaResponse de(EstadoCuenta estado) {
        List<CuentaDetalle> cuentas = estado.cuentas().stream()
                .map(detalle -> new CuentaDetalle(
                        detalle.cuenta().getNumeroCuenta(),
                        detalle.cuenta().getTipo(),
                        detalle.cuenta().isEstado(),
                        detalle.cuenta().getSaldoInicial(),
                        detalle.cuenta().getSaldoDisponible(),
                        detalle.movimientos().stream().map(MovimientoDetalle::de).toList()))
                .toList();
        return new EstadoCuentaResponse(estado.cliente().clienteId(), estado.cliente().nombre(),
                estado.desde(), estado.hasta(), cuentas);
    }
}
