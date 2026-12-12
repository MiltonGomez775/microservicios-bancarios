package com.banco.clientes.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface ClienteJpaRepository extends JpaRepository<ClienteEntity, Long> {

    Optional<ClienteEntity> findByClienteId(UUID clienteId);

    boolean existsByIdentificacion(String identificacion);

    Optional<ClienteEntity> findByIdentificacion(String identificacion);
}
