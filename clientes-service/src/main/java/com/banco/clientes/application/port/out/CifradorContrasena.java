package com.banco.clientes.application.port.out;

public interface CifradorContrasena {

    String cifrar(String contrasena);

    boolean coincide(String contrasena, String contrasenaCifrada);
}
