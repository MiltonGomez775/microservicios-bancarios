package com.banco.clientes.infrastructure.messaging;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

interface OutboxJpaRepository extends JpaRepository<OutboxEntity, Long> {

    /**
     * El pendiente más antiguo, bloqueado hasta el fin de la transacción. No se usa
     * SKIP LOCKED a propósito: otra réplica adelantaría eventos posteriores.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<OutboxEntity> findFirstByEnviadoEnIsNullOrderById();
}
