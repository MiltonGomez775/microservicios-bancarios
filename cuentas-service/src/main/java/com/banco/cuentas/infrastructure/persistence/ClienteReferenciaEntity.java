package com.banco.cuentas.infrastructure.persistence;

import com.banco.cuentas.domain.model.ClienteReferencia;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "cliente_referencia")
public class ClienteReferenciaEntity {

    @Id
    @Column(name = "cliente_id")
    private UUID clienteId;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false)
    private boolean estado;

    @Column(name = "version_evento", nullable = false)
    private long versionEvento;

    protected ClienteReferenciaEntity() {
    }

    static ClienteReferenciaEntity desde(ClienteReferencia cliente) {
        ClienteReferenciaEntity entidad = new ClienteReferenciaEntity();
        entidad.clienteId = cliente.clienteId();
        entidad.nombre = cliente.nombre();
        entidad.estado = cliente.estado();
        entidad.versionEvento = cliente.version();
        return entidad;
    }

    ClienteReferencia aDominio() {
        return new ClienteReferencia(clienteId, nombre, estado, versionEvento);
    }
}
