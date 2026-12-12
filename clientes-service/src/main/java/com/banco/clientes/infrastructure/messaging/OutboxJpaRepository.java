package com.banco.clientes.infrastructure.messaging;

import jakarta.persistence.LockModeType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

interface OutboxJpaRepository extends JpaRepository<OutboxEntity, Long> {

    /** El bloqueo evita que dos réplicas envíen el mismo lote a la vez. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<OutboxEntity> findTop50ByEnviadoEnIsNullOrderById();
}
