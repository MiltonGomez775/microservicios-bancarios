package com.banco.clientes.domain.model;

import com.banco.clientes.domain.exception.DatoInvalidoException;

public abstract class Persona {

    private static final int EDAD_MAXIMA = 120;

    private final Long id;
    private String nombre;
    private Genero genero;
    private int edad;
    private String identificacion;
    private String direccion;
    private String telefono;

    protected Persona(Long id, DatosPersona datos) {
        this.id = id;
        actualizarDatos(datos);
    }

    public final void actualizarDatos(DatosPersona datos) {
        if (datos == null) {
            throw new DatoInvalidoException("Los datos de la persona son obligatorios");
        }
        if (datos.genero() == null) {
            throw new DatoInvalidoException("El género es obligatorio");
        }
        if (datos.edad() == null || datos.edad() < 0 || datos.edad() > EDAD_MAXIMA) {
            throw new DatoInvalidoException("La edad debe estar entre 0 y " + EDAD_MAXIMA);
        }
        String nuevoNombre = requerido(datos.nombre(), "nombre");
        String nuevaIdentificacion = requerido(datos.identificacion(), "identificación");
        String nuevaDireccion = requerido(datos.direccion(), "dirección");
        String nuevoTelefono = requerido(datos.telefono(), "teléfono");

        this.nombre = nuevoNombre;
        this.genero = datos.genero();
        this.edad = datos.edad();
        this.identificacion = nuevaIdentificacion;
        this.direccion = nuevaDireccion;
        this.telefono = nuevoTelefono;
    }

    protected static String requerido(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new DatoInvalidoException("El campo " + campo + " es obligatorio");
        }
        return valor.strip();
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public Genero getGenero() {
        return genero;
    }

    public int getEdad() {
        return edad;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public DatosPersona getDatos() {
        return new DatosPersona(nombre, genero, edad, identificacion, direccion, telefono);
    }
}
