package com.banco.cuentas.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.banco.cuentas.application.port.in.Solicitante;
import com.banco.cuentas.application.port.out.CuentaRepository;
import com.banco.cuentas.application.port.out.MovimientoRepository;
import com.banco.cuentas.application.port.out.Transaccion;
import com.banco.cuentas.application.service.MovimientoService;
import com.banco.cuentas.domain.exception.CuentaNoEncontradaException;
import com.banco.cuentas.domain.exception.MovimientoNoModificableException;
import com.banco.cuentas.domain.exception.SaldoNoDisponibleException;
import com.banco.cuentas.domain.model.Cuenta;
import com.banco.cuentas.domain.model.Movimiento;
import com.banco.cuentas.domain.model.TipoCuenta;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class MovimientoServiceTest {

    private final CuentaRepository cuentas = mock(CuentaRepository.class);
    private final MovimientoRepository movimientos = mock(MovimientoRepository.class);
    private final Transaccion directa = new Transaccion() {
        @Override
        public <T> T ejecutar(Supplier<T> bloque) {
            return bloque.get();
        }
    };
    private final MovimientoService servicio =
            new MovimientoService(cuentas, movimientos, directa, Clock.systemUTC());

    private final UUID dueno = UUID.randomUUID();
    private final Cuenta cuenta = Cuenta.nueva(
            "225487", dueno, TipoCuenta.CORRIENTE, new BigDecimal("100"), true);

    @Test
    void registrarGuardaElSaldoNuevoYElMovimiento() {
        when(cuentas.buscarParaActualizar("225487")).thenReturn(Optional.of(cuenta));

        servicio.registrar("225487", new BigDecimal("600"), null);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("700");
        verify(cuentas).guardar(cuenta);
        verify(movimientos).guardar(any());
    }

    @Test
    void soloSePuedeCorregirElUltimoMovimiento() {
        Movimiento primero = cuenta.registrar(BigDecimal.TEN, OffsetDateTime.now());
        Movimiento segundo = cuenta.registrar(BigDecimal.ONE, OffsetDateTime.now());
        when(movimientos.buscar(primero.getMovimientoId())).thenReturn(Optional.of(primero));
        when(cuentas.buscarParaActualizar("225487")).thenReturn(Optional.of(cuenta));
        when(movimientos.ultimoDe("225487")).thenReturn(Optional.of(segundo));

        assertThatThrownBy(() -> servicio.corregir(primero.getMovimientoId(), BigDecimal.ONE))
                .isInstanceOf(MovimientoNoModificableException.class);
    }

    @Test
    void unClienteNoVeLosMovimientosDeOtro() {
        when(cuentas.buscar("225487")).thenReturn(Optional.of(cuenta));

        assertThatThrownBy(() -> servicio.listar(
                "225487", Solicitante.cliente(UUID.randomUUID()), 0, 20))
                .isInstanceOf(CuentaNoEncontradaException.class);
        assertThat(cuenta.perteneceA(dueno)).isTrue();
    }

    @Test
    void unaCorreccionSinSaldoNoGuardaNada() {
        Movimiento retiro = cuenta.registrar(new BigDecimal("-50"), OffsetDateTime.now());
        when(movimientos.buscar(retiro.getMovimientoId())).thenReturn(Optional.of(retiro));
        when(cuentas.buscarParaActualizar("225487")).thenReturn(Optional.of(cuenta));
        when(movimientos.ultimoDe("225487")).thenReturn(Optional.of(retiro));

        assertThatThrownBy(() -> servicio.corregir(
                retiro.getMovimientoId(), new BigDecimal("-100.01")))
                .isInstanceOf(SaldoNoDisponibleException.class);
        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("50");
        verify(cuentas, never()).guardar(any());
        verify(movimientos, never()).guardar(any());
    }

    @Test
    void sinSaldoNoSeGuardaNada() {
        when(cuentas.buscarParaActualizar("225487")).thenReturn(Optional.of(cuenta));

        assertThatThrownBy(() -> servicio.registrar("225487", new BigDecimal("-500"), null))
                .isInstanceOf(SaldoNoDisponibleException.class);
        verify(cuentas, never()).guardar(any());
        verify(movimientos, never()).guardar(any());
    }
}
