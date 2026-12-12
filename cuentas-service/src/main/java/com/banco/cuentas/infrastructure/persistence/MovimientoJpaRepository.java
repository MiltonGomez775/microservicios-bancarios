package com.banco.cuentas.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

interface MovimientoJpaRepository extends JpaRepository<MovimientoEntity, Long> {

    Optional<MovimientoEntity> findByMovimientoId(UUID movimientoId);

    Optional<MovimientoEntity> findFirstByNumeroCuentaOrderByIdDesc(String numeroCuenta);

    Page<MovimientoEntity> findByNumeroCuenta(String numeroCuenta, Pageable pagina);
}
