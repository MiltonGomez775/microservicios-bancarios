package com.banco.clientes.domain.model;

import java.util.UUID;

/**
 * Cliente del banco. Hereda de {@link Persona}. La contraseña solo se guarda
 * cifrada: el dominio nunca recibe el texto plano.
 */
public class Cliente extends Persona {

    private final UUID clienteId;
    private final Long version;
    private String contrasenaCifrada;
    private boolean estado;

    private Cliente(Long id, Long version, UUID clienteId, DatosPersona datos,
            String contrasenaCifrada, boolean estado) {
        super(id, datos);
        this.version = version;
        this.clienteId = clienteId;
        cambiarContrasena(contrasenaCifrada);
        this.estado = estado;
    }

    public static Cliente nuevo(DatosPersona datos, String contrasenaCifrada, boolean estado) {
        return new Cliente(null, null, UUID.randomUUID(), datos, contrasenaCifrada, estado);
    }

    /** Reconstruye un cliente ya guardado. */
    public static Cliente existente(Long id, Long version, UUID clienteId, DatosPersona datos,
            String contrasenaCifrada, boolean estado) {
        return new Cliente(id, version, clienteId, datos, contrasenaCifrada, estado);
    }

    public final void cambiarContrasena(String nuevaContrasenaCifrada) {
        this.contrasenaCifrada = requerido(nuevaContrasenaCifrada, "contraseña");
    }

    public void cambiarEstado(boolean nuevoEstado) {
        this.estado = nuevoEstado;
    }

    public UUID getClienteId() {
        return clienteId;
    }

    /** Versión para el control de concurrencia optimista. */
    public Long getVersion() {
        return version;
    }

    public String getContrasenaCifrada() {
        return contrasenaCifrada;
    }

    public boolean isEstado() {
        return estado;
    }
}
