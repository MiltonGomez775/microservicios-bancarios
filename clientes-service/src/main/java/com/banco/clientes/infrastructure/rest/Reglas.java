package com.banco.clientes.infrastructure.rest;

/** Listas de caracteres permitidos (validación por lista blanca). */
final class Reglas {

    static final String NOMBRE = "^\\p{L}[\\p{L}\\p{M} .'-]*$";
    static final String MENSAJE_NOMBRE = "solo admite letras, espacios, puntos, apóstrofos y guiones";
    static final String TEXTO = "^[\\p{L}\\p{M}\\p{N} .,#°'/-]+$";
    static final String MENSAJE_TEXTO = "contiene caracteres no permitidos";
    static final String IDENTIFICACION = "^[A-Za-z0-9-]{5,20}$";
    static final String MENSAJE_IDENTIFICACION = "debe tener de 5 a 20 letras, números o guiones";
    static final String TELEFONO = "^\\+?[0-9]{7,15}$";
    static final String MENSAJE_TELEFONO = "debe tener de 7 a 15 dígitos";

    private Reglas() {
    }
}
