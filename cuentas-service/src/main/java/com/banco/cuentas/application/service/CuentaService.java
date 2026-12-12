package com.banco.cuentas.application.service;

import com.banco.cuentas.application.port.in.GestionarCuentas;
import com.banco.cuentas.application.port.in.Solicitante;
import com.banco.cuentas.application.port.out.ClienteReferenciaRepository;
import com.banco.cuentas.application.port.out.CuentaRepository;
import com.banco.cuentas.application.port.out.Pagina;
import com.banco.cuentas.application.port.out.Transaccion;
import com.banco.cuentas.domain.exception.ClienteNoDisponibleException;
import com.banco.cuentas.domain.exception.CuentaDuplicadaException;
import com.banco.cuentas.domain.exception.CuentaNoEncontradaException;
import com.banco.cuentas.domain.model.ClienteReferencia;
import com.banco.cuentas.domain.model.Cuenta;
import com.banco.cuentas.domain.model.TipoCuenta;
import java.math.BigDecimal;
import java.util.UUID;

public class CuentaService implements GestionarCuentas {

    private final CuentaRepository cuentas;
    private final Transaccion transaccion;
    private final ClienteReferenciaRepository clientes;

    public CuentaService(CuentaRepository cuentas, Transaccion transaccion,
            ClienteReferenciaRepository clientes) {
        this.cuentas = cuentas;
        this.transaccion = transaccion;
        this.clientes = clientes;
    }

    @Override
    public Cuenta crear(String numeroCuenta, UUID clienteId, TipoCuenta tipo,
            BigDecimal saldoInicial, boolean estado) {
        clientes.buscar(clienteId)
                .filter(ClienteReferencia::estado)
                .orElseThrow(ClienteNoDisponibleException::new);
        if (cuentas.existe(numeroCuenta)) {
            throw new CuentaDuplicadaException();
        }
        return cuentas.guardar(
                Cuenta.nueva(numeroCuenta, clienteId, tipo, saldoInicial, estado));
    }

    @Override
    public Cuenta obtener(String numeroCuenta, Solicitante solicitante) {
        // Para un cliente, una cuenta ajena es como si no existiera.
        return cuentas.buscar(numeroCuenta)
                .filter(cuenta -> solicitante.administrador()
                        || cuenta.perteneceA(solicitante.clienteId()))
                .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta));
    }

    @Override
    public Pagina<Cuenta> listar(
            UUID clienteId, Solicitante solicitante, int pagina, int tamano) {
        UUID filtro = solicitante.administrador() ? clienteId : solicitante.clienteId();
        return cuentas.listar(filtro, pagina, tamano);
    }

    @Override
    public Cuenta actualizar(String numeroCuenta, TipoCuenta tipo, Boolean estado) {
        return transaccion.ejecutar(() -> {
            Cuenta cuenta = cuentas.buscarParaActualizar(numeroCuenta)
                    .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta));
            if (tipo != null) {
                cuenta.cambiarTipo(tipo);
            }
            if (estado != null) {
                cuenta.cambiarEstado(estado);
            }
            return cuentas.guardar(cuenta);
        });
    }
}
