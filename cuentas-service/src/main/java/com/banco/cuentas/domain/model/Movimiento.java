package com.banco.cuentas.domain.model;

import com.banco.cuentas.domain.exception.DatoInvalidoException;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Transacción registrada. No se borra; solo se puede corregir la última. */
public class Movimiento {

    private final Long id;
    private final UUID movimientoId;
    private final String numeroCuenta;
    private final OffsetDateTime fecha;
    private BigDecimal valor;
    private BigDecimal saldo;
    private BigDecimal valorOriginal;
    private OffsetDateTime fechaModificacion;

    private Movimiento(Long id, UUID movimientoId, String numeroCuenta, OffsetDateTime fecha,
            BigDecimal valor, BigDecimal saldo, BigDecimal valorOriginal,
            OffsetDateTime fechaModificacion) {
        if (fecha == null) {
            throw new DatoInvalidoException("La fecha del movimiento es obligatoria");
        }
        this.id = id;
        this.movimientoId = movimientoId;
        this.numeroCuenta = numeroCuenta;
        this.fecha = fecha;
        this.valor = valor;
        this.saldo = saldo;
        this.valorOriginal = valorOriginal;
        this.fechaModificacion = fechaModificacion;
    }

    static Movimiento nuevo(String numeroCuenta, OffsetDateTime fecha,
            BigDecimal valor, BigDecimal saldo) {
        return new Movimiento(null, UUID.randomUUID(), numeroCuenta, fecha,
                valor, saldo, null, null);
    }

    public static Movimiento existente(Long id, UUID movimientoId, String numeroCuenta,
            OffsetDateTime fecha, BigDecimal valor, BigDecimal saldo, BigDecimal valorOriginal,
            OffsetDateTime fechaModificacion) {
        return new Movimiento(id, movimientoId, numeroCuenta, fecha, valor, saldo,
                valorOriginal, fechaModificacion);
    }

    void corregir(BigDecimal nuevoValor, BigDecimal nuevoSaldo, OffsetDateTime ahora) {
        // Se conserva el primer valor registrado, para auditoría.
        if (valorOriginal == null) {
            valorOriginal = valor;
        }
        valor = nuevoValor;
        saldo = nuevoSaldo;
        fechaModificacion = ahora;
    }

    public Long getId() {
        return id;
    }

    public UUID getMovimientoId() {
        return movimientoId;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public OffsetDateTime getFecha() {
        return fecha;
    }

    public TipoMovimiento getTipo() {
        return TipoMovimiento.de(valor);
    }

    public BigDecimal getValor() {
        return valor;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public BigDecimal getValorOriginal() {
        return valorOriginal;
    }

    public OffsetDateTime getFechaModificacion() {
        return fechaModificacion;
    }
}
