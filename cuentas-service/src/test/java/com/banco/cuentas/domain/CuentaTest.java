package com.banco.cuentas.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.banco.cuentas.domain.exception.CuentaInactivaException;
import com.banco.cuentas.domain.exception.DatoInvalidoException;
import com.banco.cuentas.domain.exception.SaldoNoDisponibleException;
import com.banco.cuentas.domain.model.Cuenta;
import com.banco.cuentas.domain.model.Movimiento;
import com.banco.cuentas.domain.model.TipoCuenta;
import com.banco.cuentas.domain.model.TipoMovimiento;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CuentaTest {

    private final OffsetDateTime ahora = OffsetDateTime.parse("2022-02-10T10:00:00-05:00");

    private Cuenta cuenta(String saldo, boolean activa) {
        return Cuenta.nueva("478758", UUID.randomUUID(), TipoCuenta.AHORROS,
                new BigDecimal(saldo), activa);
    }

    @Test
    void unRetiroDescuentaElSaldoYQuedaRegistrado() {
        Cuenta cuenta = cuenta("2000", true);

        Movimiento movimiento = cuenta.registrar(new BigDecimal("-575"), ahora);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("1425");
        assertThat(movimiento.getSaldo()).isEqualByComparingTo("1425");
        assertThat(movimiento.getTipo()).isEqualTo(TipoMovimiento.RETIRO);
    }

    @Test
    void sePuedeRetirarHastaDejarLaCuentaEnCero() {
        Cuenta cuenta = cuenta("540", true);

        cuenta.registrar(new BigDecimal("-540"), ahora);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("0");
    }

    @Test
    void rechazaValorCeroOConMasDeDosDecimales() {
        Cuenta cuenta = cuenta("100", true);

        assertThatThrownBy(() -> cuenta.registrar(BigDecimal.ZERO, ahora))
                .isInstanceOf(DatoInvalidoException.class);
        assertThatThrownBy(() -> cuenta.registrar(new BigDecimal("0.001"), ahora))
                .isInstanceOf(DatoInvalidoException.class);
    }

    @Test
    void unaCuentaInactivaNoAceptaMovimientos() {
        assertThatThrownBy(() -> cuenta("100", false).registrar(BigDecimal.TEN, ahora))
                .isInstanceOf(CuentaInactivaException.class);
    }

    @Test
    void corregirElUltimoMovimientoRecalculaElSaldoYGuardaElOriginal() {
        Cuenta cuenta = cuenta("1000", true);
        Movimiento movimiento = cuenta.registrar(new BigDecimal("-300"), ahora);

        cuenta.corregir(movimiento, new BigDecimal("-200"), ahora.plusMinutes(1));

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("800");
        assertThat(movimiento.getSaldo()).isEqualByComparingTo("800");
        assertThat(movimiento.getValorOriginal()).isEqualByComparingTo("-300");
    }

    @Test
    void sinSaldoSuficienteAvisaYNoCambiaNada() {
        Cuenta cuenta = cuenta("100", true);

        assertThatThrownBy(() -> cuenta.registrar(new BigDecimal("-100.01"), ahora))
                .isInstanceOf(SaldoNoDisponibleException.class)
                .hasMessage("Saldo no disponible");
        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("100");
    }

    @Test
    void unaCorreccionTampocoPuedeDejarElSaldoEnNegativo() {
        Cuenta cuenta = cuenta("100", true);
        Movimiento movimiento = cuenta.registrar(new BigDecimal("-50"), ahora);

        assertThatThrownBy(() -> cuenta.corregir(movimiento, new BigDecimal("-200"), ahora))
                .isInstanceOf(SaldoNoDisponibleException.class);
        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("50");
        assertThat(movimiento.getValor()).isEqualByComparingTo("-50");
    }
}
