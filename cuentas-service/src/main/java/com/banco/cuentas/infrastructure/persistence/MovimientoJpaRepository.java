package com.banco.cuentas.infrastructure.persistence;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface MovimientoJpaRepository extends JpaRepository<MovimientoEntity, Long> {

    Optional<MovimientoEntity> findByMovimientoId(UUID movimientoId);

    Optional<MovimientoEntity> findFirstByNumeroCuentaOrderByIdDesc(String numeroCuenta);

    Page<MovimientoEntity> findByNumeroCuenta(String numeroCuenta, Pageable pagina);

    @Query("""
            select m from MovimientoEntity m
            where m.numeroCuenta in ?1 and m.fecha >= ?2 and m.fecha < ?3
            order by m.fecha, m.id""")
    List<MovimientoEntity> entre(
            Collection<String> numerosCuenta, OffsetDateTime desde, OffsetDateTime antesDe);
}
