package com.banco.cuentas.infrastructure.persistence;

import com.banco.cuentas.domain.model.Movimiento;
import com.banco.cuentas.domain.model.TipoMovimiento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "movimiento")
public class MovimientoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "movimiento_id", nullable = false, unique = true, updatable = false)
    private UUID movimientoId;

    @Column(name = "numero_cuenta", nullable = false, updatable = false, length = 20)
    private String numeroCuenta;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimiento tipo;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal saldo;

    @Column(name = "valor_original", precision = 14, scale = 2)
    private BigDecimal valorOriginal;

    @Column(name = "fecha_modificacion")
    private OffsetDateTime fechaModificacion;

    protected MovimientoEntity() {
    }

    static MovimientoEntity desde(Movimiento movimiento) {
        MovimientoEntity entidad = new MovimientoEntity();
        entidad.id = movimiento.getId();
        entidad.movimientoId = movimiento.getMovimientoId();
        entidad.numeroCuenta = movimiento.getNumeroCuenta();
        entidad.fecha = movimiento.getFecha();
        entidad.tipo = movimiento.getTipo();
        entidad.valor = movimiento.getValor();
        entidad.saldo = movimiento.getSaldo();
        entidad.valorOriginal = movimiento.getValorOriginal();
        entidad.fechaModificacion = movimiento.getFechaModificacion();
        return entidad;
    }

    Movimiento aDominio() {
        return Movimiento.existente(id, movimientoId, numeroCuenta, fecha, valor, saldo,
                valorOriginal, fechaModificacion);
    }
}
