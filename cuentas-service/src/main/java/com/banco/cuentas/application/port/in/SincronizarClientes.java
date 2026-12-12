package com.banco.cuentas.application.port.in;

import com.banco.cuentas.domain.model.ClienteReferencia;

public interface SincronizarClientes {

    void aplicar(ClienteReferencia cliente);
}
