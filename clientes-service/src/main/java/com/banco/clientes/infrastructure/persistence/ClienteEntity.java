package com.banco.clientes.infrastructure.persistence;

import com.banco.clientes.domain.model.Cliente;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "cliente")
@PrimaryKeyJoinColumn(name = "persona_id")
public class ClienteEntity extends PersonaEntity {

    @Column(name = "cliente_id", nullable = false, unique = true, updatable = false)
    private UUID clienteId;

    @Column(nullable = false, length = 100)
    private String contrasena;

    @Column(nullable = false)
    private boolean estado;

    protected ClienteEntity() {
    }

    private ClienteEntity(Cliente cliente) {
        super(cliente.getId(), cliente.getVersion());
        this.clienteId = cliente.getClienteId();
        this.contrasena = cliente.getContrasenaCifrada();
        this.estado = cliente.isEstado();
        copiarDatos(cliente.getDatos());
    }

    static ClienteEntity desde(Cliente cliente) {
        return new ClienteEntity(cliente);
    }

    Cliente aDominio() {
        return Cliente.existente(getId(), getVersion(), clienteId, datos(), contrasena, estado);
    }
}
