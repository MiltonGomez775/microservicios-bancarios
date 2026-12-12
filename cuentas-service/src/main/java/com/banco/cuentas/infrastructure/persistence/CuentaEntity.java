package com.banco.cuentas.infrastructure.persistence;

import com.banco.cuentas.domain.model.Cuenta;
import com.banco.cuentas.domain.model.TipoCuenta;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "cuenta")
public class CuentaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(name = "numero_cuenta", nullable = false, unique = true, updatable = false, length = 20)
    private String numeroCuenta;

    @Column(name = "cliente_id", nullable = false, updatable = false)
    private UUID clienteId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoCuenta tipo;

    @Column(name = "saldo_inicial", nullable = false, updatable = false, precision = 14, scale = 2)
    private BigDecimal saldoInicial;

    @Column(name = "saldo_disponible", nullable = false, precision = 14, scale = 2)
    private BigDecimal saldoDisponible;

    @Column(nullable = false)
    private boolean estado;

    protected CuentaEntity() {
    }

    static CuentaEntity desde(Cuenta cuenta) {
        CuentaEntity entidad = new CuentaEntity();
        entidad.id = cuenta.getId();
        entidad.version = cuenta.getVersion();
        entidad.numeroCuenta = cuenta.getNumeroCuenta();
        entidad.clienteId = cuenta.getClienteId();
        entidad.tipo = cuenta.getTipo();
        entidad.saldoInicial = cuenta.getSaldoInicial();
        entidad.saldoDisponible = cuenta.getSaldoDisponible();
        entidad.estado = cuenta.isEstado();
        return entidad;
    }

    Cuenta aDominio() {
        return Cuenta.existente(id, version, numeroCuenta, clienteId, tipo,
                saldoInicial, saldoDisponible, estado);
    }
}
