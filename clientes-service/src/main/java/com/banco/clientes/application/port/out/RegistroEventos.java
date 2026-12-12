package com.banco.clientes.application.port.out;

import com.banco.clientes.domain.model.Cliente;

/** Anota que un cliente cambió, para avisar a los demás servicios. */
public interface RegistroEventos {

    void clienteCambiado(Cliente cliente);
}
