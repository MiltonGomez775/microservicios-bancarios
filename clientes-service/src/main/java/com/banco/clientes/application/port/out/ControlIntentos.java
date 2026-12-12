package com.banco.clientes.application.port.out;

/** Freno a los ataques de fuerza bruta. */
public interface ControlIntentos {

    boolean estaBloqueado(String usuario);

    void registrarFallo(String usuario);

    void registrarExito(String usuario);
}
