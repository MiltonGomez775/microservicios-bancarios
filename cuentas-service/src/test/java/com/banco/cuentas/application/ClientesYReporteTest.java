package com.banco.cuentas.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.banco.cuentas.application.port.in.EstadoCuenta;
import com.banco.cuentas.application.port.in.Solicitante;
import com.banco.cuentas.application.port.out.ClienteReferenciaRepository;
import com.banco.cuentas.application.port.out.CuentaRepository;
import com.banco.cuentas.application.port.out.MovimientoRepository;
import com.banco.cuentas.application.port.out.Transaccion;
import com.banco.cuentas.application.service.CuentaService;
import com.banco.cuentas.application.service.EstadoCuentaService;
import com.banco.cuentas.application.service.SincronizacionClientesService;
import com.banco.cuentas.domain.exception.ClienteNoDisponibleException;
import com.banco.cuentas.domain.exception.ClienteNoEncontradoException;
import com.banco.cuentas.domain.model.ClienteReferencia;
import com.banco.cuentas.domain.model.Cuenta;
import com.banco.cuentas.domain.model.Movimiento;
import com.banco.cuentas.domain.model.TipoCuenta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class ClientesYReporteTest {

    private final ClienteReferenciaRepository clientes = mock(ClienteReferenciaRepository.class);
    private final CuentaRepository cuentas = mock(CuentaRepository.class);
    private final MovimientoRepository movimientos = mock(MovimientoRepository.class);
    private final Transaccion directa = new Transaccion() {
        @Override
        public <T> T ejecutar(Supplier<T> bloque) {
            return bloque.get();
        }
    };
    private final UUID marianela = UUID.randomUUID();

    private ClienteReferencia cliente(boolean activo, long version) {
        return new ClienteReferencia(marianela, "Marianela Montalvo", activo, version);
    }

    @Test
    void unEventoAtrasadoORepetidoSeIgnora() {
        when(clientes.buscar(marianela)).thenReturn(Optional.of(cliente(false, 3)));
        SincronizacionClientesService servicio =
                new SincronizacionClientesService(clientes, directa);

        servicio.aplicar(cliente(true, 3));
        servicio.aplicar(cliente(true, 2));
        verify(clientes, never()).guardar(any());

        servicio.aplicar(cliente(true, 4));
        verify(clientes).guardar(cliente(true, 4));
    }

    @Test
    void noSeAbrenCuentasAClientesInactivos() {
        when(clientes.buscar(marianela)).thenReturn(Optional.of(cliente(false, 1)));
        CuentaService servicio = new CuentaService(cuentas, directa, clientes);

        assertThatThrownBy(() -> servicio.crear(
                "225487", marianela, TipoCuenta.CORRIENTE, BigDecimal.TEN, true))
                .isInstanceOf(ClienteNoDisponibleException.class);
        verify(cuentas, never()).guardar(any());
    }

    @Test
    void elReporteAgrupaLosMovimientosPorCuenta() {
        Cuenta corriente = Cuenta.nueva(
                "225487", marianela, TipoCuenta.CORRIENTE, new BigDecimal("100"), true);
        Cuenta ahorros = Cuenta.nueva(
                "496825", marianela, TipoCuenta.AHORROS, new BigDecimal("540"), true);
        Movimiento deposito = corriente.registrar(
                new BigDecimal("600"), OffsetDateTime.parse("2022-02-10T10:00:00-05:00"));
        when(clientes.buscar(marianela)).thenReturn(Optional.of(cliente(true, 0)));
        when(cuentas.deCliente(marianela)).thenReturn(List.of(corriente, ahorros));
        when(movimientos.entre(
                List.of("225487", "496825"),
                OffsetDateTime.parse("2022-02-01T00:00:00-05:00"),
                OffsetDateTime.parse("2022-03-01T00:00:00-05:00")))
                .thenReturn(List.of(deposito));

        EstadoCuenta estado = reporte().generar(marianela,
                LocalDate.of(2022, 2, 1), LocalDate.of(2022, 2, 28), Solicitante.admin());

        assertThat(estado.cuentas()).hasSize(2);
        assertThat(estado.cuentas().get(0).movimientos()).containsExactly(deposito);
        assertThat(estado.cuentas().get(1).movimientos()).isEmpty();
    }

    @Test
    void unClienteNoPuedePedirElReporteDeOtro() {
        assertThatThrownBy(() -> reporte().generar(marianela,
                LocalDate.of(2022, 2, 1), LocalDate.of(2022, 2, 28),
                Solicitante.cliente(UUID.randomUUID())))
                .isInstanceOf(ClienteNoEncontradoException.class);
    }

    private EstadoCuentaService reporte() {
        return new EstadoCuentaService(
                clientes, cuentas, movimientos, ZoneId.of("America/Guayaquil"));
    }
}
