package com.banco.clientes.application;

import com.banco.clientes.application.port.out.CifradorContrasena;

class CifradorFalso implements CifradorContrasena {

    @Override
    public String cifrar(String contrasena) {
        return "cifrada:" + contrasena;
    }

    @Override
    public boolean coincide(String contrasena, String contrasenaCifrada) {
        return cifrar(contrasena).equals(contrasenaCifrada);
    }
}
