package com.banco.clientes.application.port.out;

import com.banco.clientes.domain.model.Rol;

public interface EmisorToken {

    Token emitir(String sujeto, Rol rol);
}
