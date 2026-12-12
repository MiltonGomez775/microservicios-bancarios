package com.banco.cuentas.application.port.out;

import com.banco.cuentas.domain.model.Cuenta;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CuentaRepository {

    Cuenta guardar(Cuenta cuenta);

    Optional<Cuenta> buscar(String numeroCuenta);

    /** Lee la cuenta y la bloquea hasta el final de la transacción. */
    Optional<Cuenta> buscarParaActualizar(String numeroCuenta);

    boolean existe(String numeroCuenta);

    List<Cuenta> deCliente(UUID clienteId);

    /** Con {@code clienteId} nulo lista todas. */
    Pagina<Cuenta> listar(UUID clienteId, int pagina, int tamano);
}
