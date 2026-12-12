package com.banco.clientes.application.port.out;

import java.util.function.Supplier;

/** Ejecuta un bloque de forma atómica, sin que la aplicación conozca Spring. */
public interface Transaccion {

    <T> T ejecutar(Supplier<T> bloque);
}
