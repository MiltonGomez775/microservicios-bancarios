package com.banco.cuentas.domain.model;

import com.banco.cuentas.domain.exception.CuentaInactivaException;
import com.banco.cuentas.domain.exception.DatoInvalidoException;
import com.banco.cuentas.domain.exception.SaldoNoDisponibleException;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Cuenta bancaria. Es la única que puede cambiar su saldo. */
public class Cuenta {

    private final Long id;
    private final Long version;
    private final String numeroCuenta;
    private final UUID clienteId;
    private final BigDecimal saldoInicial;
    private BigDecimal saldoDisponible;
    private TipoCuenta tipo;
    private boolean estado;

    private Cuenta(Long id, Long version, String numeroCuenta, UUID clienteId, TipoCuenta tipo,
            BigDecimal saldoInicial, BigDecimal saldoDisponible, boolean estado) {
        if (numeroCuenta == null || numeroCuenta.isBlank()) {
            throw new DatoInvalidoException("El número de cuenta es obligatorio");
        }
        if (clienteId == null) {
            throw new DatoInvalidoException("La cuenta debe pertenecer a un cliente");
        }
        this.id = id;
        this.version = version;
        this.numeroCuenta = numeroCuenta;
        this.clienteId = clienteId;
        this.saldoInicial = Dinero.normalizar(saldoInicial, "saldoInicial");
        this.saldoDisponible = Dinero.normalizar(saldoDisponible, "saldoDisponible");
        if (this.saldoInicial.signum() < 0) {
            throw new DatoInvalidoException("El saldo inicial no puede ser negativo");
        }
        cambiarTipo(tipo);
        this.estado = estado;
    }

    public static Cuenta nueva(String numeroCuenta, UUID clienteId, TipoCuenta tipo,
            BigDecimal saldoInicial, boolean estado) {
        return new Cuenta(null, null, numeroCuenta, clienteId, tipo,
                saldoInicial, saldoInicial, estado);
    }

    /** Reconstruye una cuenta ya guardada. */
    public static Cuenta existente(Long id, Long version, String numeroCuenta, UUID clienteId,
            TipoCuenta tipo, BigDecimal saldoInicial, BigDecimal saldoDisponible, boolean estado) {
        return new Cuenta(id, version, numeroCuenta, clienteId, tipo,
                saldoInicial, saldoDisponible, estado);
    }

    /**
     * Aplica un depósito o retiro y devuelve el movimiento que lo registra.
     *
     * @throws SaldoNoDisponibleException si el saldo resultante sería negativo
     * @throws CuentaInactivaException si la cuenta está inactiva
     * @throws DatoInvalidoException si el valor es cero o no es un importe válido
     */
    public Movimiento registrar(BigDecimal valor, OffsetDateTime fecha) {
        exigirActiva();
        BigDecimal importe = importeValido(valor);
        saldoDisponible = saldoResultante(saldoDisponible.add(importe));
        return Movimiento.nuevo(numeroCuenta, fecha, importe, saldoDisponible);
    }

    /**
     * Corrige el valor del último movimiento de la cuenta y recalcula el saldo.
     * Quien llama debe garantizar que es el último.
     *
     * @throws SaldoNoDisponibleException si el saldo resultante sería negativo
     * @throws CuentaInactivaException si la cuenta está inactiva
     * @throws DatoInvalidoException si el valor es cero o no es un importe válido
     */
    public void corregir(Movimiento ultimo, BigDecimal nuevoValor, OffsetDateTime ahora) {
        exigirActiva();
        BigDecimal importe = importeValido(nuevoValor);
        saldoDisponible = saldoResultante(saldoDisponible.subtract(ultimo.getValor()).add(importe));
        ultimo.corregir(importe, saldoDisponible, ahora);
    }

    private void exigirActiva() {
        if (!estado) {
            throw new CuentaInactivaException();
        }
    }

    private static BigDecimal importeValido(BigDecimal valor) {
        BigDecimal importe = Dinero.normalizar(valor, "valor");
        if (importe.signum() == 0) {
            throw new DatoInvalidoException("El valor del movimiento no puede ser cero");
        }
        return importe;
    }

    private static BigDecimal saldoResultante(BigDecimal saldo) {
        // F3: nunca se permite saldo negativo; un retiro exacto que deja 0 sí es válido.
        if (saldo.signum() < 0) {
            throw new SaldoNoDisponibleException();
        }
        return Dinero.normalizar(saldo, "saldo");
    }

    public void cambiarTipo(TipoCuenta nuevoTipo) {
        if (nuevoTipo == null) {
            throw new DatoInvalidoException("El tipo de cuenta es obligatorio");
        }
        this.tipo = nuevoTipo;
    }

    public void cambiarEstado(boolean nuevoEstado) {
        this.estado = nuevoEstado;
    }

    public boolean perteneceA(UUID cliente) {
        return clienteId.equals(cliente);
    }

    public Long getId() {
        return id;
    }

    public Long getVersion() {
        return version;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public UUID getClienteId() {
        return clienteId;
    }

    public TipoCuenta getTipo() {
        return tipo;
    }

    public BigDecimal getSaldoInicial() {
        return saldoInicial;
    }

    public BigDecimal getSaldoDisponible() {
        return saldoDisponible;
    }

    public boolean isEstado() {
        return estado;
    }
}
