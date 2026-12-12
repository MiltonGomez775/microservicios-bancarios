package com.banco.clientes.domain.model;

public enum Rol {
    /** Operador del banco: administra clientes. */
    ADMIN,
    /** Cliente autenticado: solo accede a lo suyo. */
    CLIENTE
}
