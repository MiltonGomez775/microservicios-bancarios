package com.banco.cuentas.application.service;

import com.banco.cuentas.application.port.in.GestionarMovimientos;
import com.banco.cuentas.application.port.in.Solicitante;
import com.banco.cuentas.application.port.out.CuentaRepository;
import com.banco.cuentas.application.port.out.MovimientoRepository;
import com.banco.cuentas.application.port.out.Pagina;
import com.banco.cuentas.application.port.out.Transaccion;
import com.banco.cuentas.domain.exception.CuentaNoEncontradaException;
import com.banco.cuentas.domain.exception.DatoInvalidoException;
import com.banco.cuentas.domain.exception.MovimientoNoEncontradoException;
import com.banco.cuentas.domain.exception.MovimientoNoModificableException;
import com.banco.cuentas.domain.model.Cuenta;
import com.banco.cuentas.domain.model.Movimiento;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;

public class MovimientoService implements GestionarMovimientos {

    private final CuentaRepository cuentas;
    private final MovimientoRepository movimientos;
    private final Transaccion transaccion;
    private final Clock reloj;

    public MovimientoService(CuentaRepository cuentas, MovimientoRepository movimientos,
            Transaccion transaccion, Clock reloj) {
        this.cuentas = cuentas;
        this.movimientos = movimientos;
        this.transaccion = transaccion;
        this.reloj = reloj;
    }

    @Override
    public Movimiento registrar(String numeroCuenta, BigDecimal valor, OffsetDateTime fecha) {
        OffsetDateTime ahora = OffsetDateTime.now(reloj);
        if (fecha != null && fecha.isAfter(ahora)) {
            throw new DatoInvalidoException("La fecha del movimiento no puede ser futura");
        }
        // Saldo y movimiento se guardan juntos o no se guarda nada.
        return transaccion.ejecutar(() -> {
            Cuenta cuenta = bloquear(numeroCuenta);
            Movimiento movimiento = cuenta.registrar(valor, fecha != null ? fecha : ahora);
            cuentas.guardar(cuenta);
            return movimientos.guardar(movimiento);
        });
    }

    @Override
    public Movimiento obtener(UUID movimientoId, Solicitante solicitante) {
        Movimiento movimiento = buscar(movimientoId);
        boolean visible = solicitante.administrador()
                || cuentas.buscar(movimiento.getNumeroCuenta())
                        .filter(cuenta -> cuenta.perteneceA(solicitante.clienteId()))
                        .isPresent();
        if (!visible) {
            throw new MovimientoNoEncontradoException();
        }
        return movimiento;
    }

    @Override
    public Pagina<Movimiento> listar(
            String numeroCuenta, Solicitante solicitante, int pagina, int tamano) {
        cuentas.buscar(numeroCuenta)
                .filter(cuenta -> solicitante.administrador()
                        || cuenta.perteneceA(solicitante.clienteId()))
                .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta));
        return movimientos.listar(numeroCuenta, pagina, tamano);
    }

    @Override
    public Movimiento corregir(UUID movimientoId, BigDecimal nuevoValor) {
        return transaccion.ejecutar(() -> {
            Cuenta cuenta = bloquear(buscar(movimientoId).getNumeroCuenta());
            // Con la cuenta bloqueada nadie puede agregar otro movimiento.
            Movimiento ultimo = movimientos.ultimoDe(cuenta.getNumeroCuenta())
                    .filter(candidato -> candidato.getMovimientoId().equals(movimientoId))
                    .orElseThrow(MovimientoNoModificableException::new);
            cuenta.corregir(ultimo, nuevoValor, OffsetDateTime.now(reloj));
            cuentas.guardar(cuenta);
            return movimientos.guardar(ultimo);
        });
    }

    private Cuenta bloquear(String numeroCuenta) {
        return cuentas.buscarParaActualizar(numeroCuenta)
                .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta));
    }

    private Movimiento buscar(UUID movimientoId) {
        return movimientos.buscar(movimientoId)
                .orElseThrow(MovimientoNoEncontradoException::new);
    }
}
