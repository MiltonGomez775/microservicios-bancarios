package com.banco.cuentas.infrastructure.persistence;

import com.banco.cuentas.application.port.out.ClienteReferenciaRepository;
import com.banco.cuentas.domain.model.ClienteReferencia;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class ClienteReferenciaRepositoryAdapter implements ClienteReferenciaRepository {

    private final ClienteReferenciaJpaRepository jpa;

    ClienteReferenciaRepositoryAdapter(ClienteReferenciaJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<ClienteReferencia> buscar(UUID clienteId) {
        return jpa.findById(clienteId).map(ClienteReferenciaEntity::aDominio);
    }

    @Override
    public void guardar(ClienteReferencia cliente) {
        jpa.save(ClienteReferenciaEntity.desde(cliente));
    }
}
