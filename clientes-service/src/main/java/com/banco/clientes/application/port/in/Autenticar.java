package com.banco.clientes.application.port.in;

import com.banco.clientes.application.port.out.Token;

public interface Autenticar {

    Token iniciarSesion(String usuario, String contrasena);
}
