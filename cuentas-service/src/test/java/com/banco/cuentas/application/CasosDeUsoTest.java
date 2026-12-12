package com.banco.cuentas.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.banco.cuentas.application.port.in.Solicitante;
import com.banco.cuentas.application.port.out.ClienteReferenciaRepository;
import com.banco.cuentas.application.port.out.CuentaRepository;
import com.banco.cuentas.application.port.out.MovimientoRepository;
import com.banco.cuentas.application.port.out.Transaccion;
import com.banco.cuentas.application.service.CuentaService;
import com.banco.cuentas.application.service.EstadoCuentaService;
import com.banco.cuentas.application.service.MovimientoService;
import com.banco.cuentas.domain.exception.ClienteNoDisponibleException;
import com.banco.cuentas.domain.exception.ClienteNoEncontradoException;
import com.banco.cuentas.domain.exception.CuentaDuplicadaException;
import com.banco.cuentas.domain.exception.CuentaNoEncontradaException;
import com.banco.cuentas.domain.exception.DatoInvalidoException;
import com.banco.cuentas.domain.exception.MovimientoNoEncontradoException;
import com.banco.cuentas.domain.model.ClienteReferencia;
import com.banco.cuentas.domain.model.Cuenta;
import com.banco.cuentas.domain.model.Movimiento;
import com.banco.cuentas.domain.model.TipoCuenta;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

/** Reglas de los casos de uso: altas, permisos, errores y validaciones. */
class CasosDeUsoTest {

    private final CuentaRepository cuentas = mock(CuentaRepository.class);
    private final MovimientoRepository movimientos = mock(MovimientoRepository.class);
    private final ClienteReferenciaRepository clientes = mock(ClienteReferenciaRepository.class);
    private final Transaccion directa = new Transaccion() {
        @Override
        public <T> T ejecutar(Supplier<T> bloque) {
            return bloque.get();
        }
    };
    private final Clock reloj =
            Clock.fixed(Instant.parse("2026-03-01T12:00:00Z"), ZoneOffset.UTC);

    private final CuentaService cuentaService = new CuentaService(cuentas, directa, clientes);
    private final MovimientoService movimientoService =
            new MovimientoService(cuentas, movimientos, directa, reloj);
    private final EstadoCuentaService reportes = new EstadoCuentaService(
            clientes, cuentas, movimientos, ZoneId.of("America/Guayaquil"));

    private final UUID dueno = UUID.randomUUID();
    private final Solicitante otro = Solicitante.cliente(UUID.randomUUID());
    private final Cuenta cuenta = Cuenta.nueva(
            "225487", dueno, TipoCuenta.CORRIENTE, new BigDecimal("100"), true);

    private void clienteActivo() {
        when(clientes.buscar(dueno)).thenReturn(
                Optional.of(new ClienteReferencia(dueno, "Marianela Montalvo", true, 0)));
    }

    // ---------- cuentas ----------

    @Test
    void creaLaCuentaDeUnClienteActivo() {
        clienteActivo();

        cuentaService.crear("225487", dueno, TipoCuenta.CORRIENTE, BigDecimal.TEN, true);

        verify(cuentas).guardar(any());
    }

    @Test
    void noRepiteElNumeroDeCuenta() {
        clienteActivo();
        when(cuentas.existe("225487")).thenReturn(true);

        assertThatThrownBy(() -> cuentaService.crear(
                "225487", dueno, TipoCuenta.CORRIENTE, BigDecimal.TEN, true))
                .isInstanceOf(CuentaDuplicadaException.class);
        verify(cuentas, never()).guardar(any());
    }

    @Test
    void noAbreCuentasAUnClienteDesconocido() {
        assertThatThrownBy(() -> cuentaService.crear(
                "225487", dueno, TipoCuenta.CORRIENTE, BigDecimal.TEN, true))
                .isInstanceOf(ClienteNoDisponibleException.class);
    }

    @Test
    void soloElDuenoYElAdministradorVenLaCuenta() {
        when(cuentas.buscar("225487")).thenReturn(Optional.of(cuenta));

        assertThat(cuentaService.obtener("225487", Solicitante.admin())).isSameAs(cuenta);
        assertThat(cuentaService.obtener("225487", Solicitante.cliente(dueno))).isSameAs(cuenta);
        assertThatThrownBy(() -> cuentaService.obtener("225487", otro))
                .isInstanceOf(CuentaNoEncontradaException.class);
    }

    @Test
    void unClienteNoPuedeListarCuentasAjenasAunqueLoPida() {
        cuentaService.listar(dueno, otro, 0, 20);

        // Se ignora el filtro enviado y se usa la identidad del token.
        verify(cuentas).listar(otro.clienteId(), 0, 20);
        verify(cuentas, never()).listar(dueno, 0, 20);
    }

    @Test
    void actualizaSoloLosCamposEnviados() {
        when(cuentas.buscarParaActualizar("225487")).thenReturn(Optional.of(cuenta));

        cuentaService.actualizar("225487", TipoCuenta.AHORROS, null);
        assertThat(cuenta.getTipo()).isEqualTo(TipoCuenta.AHORROS);
        assertThat(cuenta.isEstado()).isTrue();

        cuentaService.actualizar("225487", null, false);
        assertThat(cuenta.getTipo()).isEqualTo(TipoCuenta.AHORROS);
        assertThat(cuenta.isEstado()).isFalse();
    }

    @Test
    void noActualizaUnaCuentaInexistente() {
        assertThatThrownBy(() -> cuentaService.actualizar("000000", null, false))
                .isInstanceOf(CuentaNoEncontradaException.class);
    }

    // ---------- movimientos ----------

    @Test
    void rechazaFechasFuturasYCuentasInexistentes() {
        OffsetDateTime manana = OffsetDateTime.now(reloj).plusDays(1);

        assertThatThrownBy(() -> movimientoService.registrar("225487", BigDecimal.TEN, manana))
                .isInstanceOf(DatoInvalidoException.class);
        assertThatThrownBy(() -> movimientoService.registrar("000000", BigDecimal.TEN, null))
                .isInstanceOf(CuentaNoEncontradaException.class);
        verify(movimientos, never()).guardar(any());
    }

    @Test
    void soloElDuenoYElAdministradorVenUnMovimiento() {
        Movimiento movimiento = cuenta.registrar(BigDecimal.TEN, OffsetDateTime.now(reloj));
        UUID id = movimiento.getMovimientoId();
        when(movimientos.buscar(id)).thenReturn(Optional.of(movimiento));
        when(cuentas.buscar("225487")).thenReturn(Optional.of(cuenta));

        assertThat(movimientoService.obtener(id, Solicitante.admin())).isSameAs(movimiento);
        assertThat(movimientoService.obtener(id, Solicitante.cliente(dueno))).isSameAs(movimiento);
        assertThatThrownBy(() -> movimientoService.obtener(id, otro))
                .isInstanceOf(MovimientoNoEncontradoException.class);
        assertThatThrownBy(() -> movimientoService.obtener(UUID.randomUUID(), Solicitante.admin()))
                .isInstanceOf(MovimientoNoEncontradoException.class);
    }

    @Test
    void elDuenoListaSusMovimientos() {
        when(cuentas.buscar("225487")).thenReturn(Optional.of(cuenta));

        movimientoService.listar("225487", Solicitante.cliente(dueno), 0, 20);

        verify(movimientos).listar("225487", 0, 20);
    }

    @Test
    void corregirElUltimoActualizaElSaldo() {
        Movimiento ultimo = cuenta.registrar(BigDecimal.TEN, OffsetDateTime.now(reloj));
        when(movimientos.buscar(ultimo.getMovimientoId())).thenReturn(Optional.of(ultimo));
        when(cuentas.buscarParaActualizar("225487")).thenReturn(Optional.of(cuenta));
        when(movimientos.ultimoDe("225487")).thenReturn(Optional.of(ultimo));

        movimientoService.corregir(ultimo.getMovimientoId(), new BigDecimal("30"));

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("130");
        verify(movimientos).guardar(ultimo);
    }

    // ---------- reporte ----------

    @Test
    void validaElRangoDeFechasDelReporte() {
        LocalDate hoy = LocalDate.of(2026, 3, 1);

        assertThatThrownBy(() -> reportes.generar(
                dueno, hoy, hoy.minusDays(1), Solicitante.admin()))
                .isInstanceOf(DatoInvalidoException.class);
        assertThatThrownBy(() -> reportes.generar(
                dueno, hoy.minusDays(366), hoy, Solicitante.admin()))
                .isInstanceOf(DatoInvalidoException.class);
    }

    @Test
    void elReporteDeUnClienteDesconocidoNoExiste() {
        LocalDate hoy = LocalDate.of(2026, 3, 1);

        assertThatThrownBy(() -> reportes.generar(dueno, hoy, hoy, Solicitante.admin()))
                .isInstanceOf(ClienteNoEncontradoException.class);
    }
}
