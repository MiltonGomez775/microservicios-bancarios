package com.banco.cuentas.infrastructure.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface ClienteReferenciaJpaRepository extends JpaRepository<ClienteReferenciaEntity, UUID> {
}
