package com.banco.cuentas.application.service;

import com.banco.cuentas.application.port.in.SincronizarClientes;
import com.banco.cuentas.application.port.out.ClienteReferenciaRepository;
import com.banco.cuentas.application.port.out.Transaccion;
import com.banco.cuentas.domain.model.ClienteReferencia;

/** Idempotente: recibir dos veces el mismo evento no cambia nada. */
public class SincronizacionClientesService implements SincronizarClientes {

    private final ClienteReferenciaRepository clientes;
    private final Transaccion transaccion;

    public SincronizacionClientesService(
            ClienteReferenciaRepository clientes, Transaccion transaccion) {
        this.clientes = clientes;
        this.transaccion = transaccion;
    }

    @Override
    public void aplicar(ClienteReferencia cliente) {
        transaccion.ejecutar(() -> {
            boolean vigente = clientes.buscar(cliente.clienteId())
                    .map(cliente::esMasRecienteQue)
                    .orElse(true);
            if (vigente) {
                clientes.guardar(cliente);
            }
            return vigente;
        });
    }
}
