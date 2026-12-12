package com.banco.cuentas.infrastructure.persistence;

import com.banco.cuentas.application.port.out.MovimientoRepository;
import com.banco.cuentas.application.port.out.Pagina;
import com.banco.cuentas.domain.model.Movimiento;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
public class MovimientoRepositoryAdapter implements MovimientoRepository {

    private final MovimientoJpaRepository jpa;

    MovimientoRepositoryAdapter(MovimientoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Movimiento guardar(Movimiento movimiento) {
        return jpa.saveAndFlush(MovimientoEntity.desde(movimiento)).aDominio();
    }

    @Override
    public Optional<Movimiento> buscar(UUID movimientoId) {
        return jpa.findByMovimientoId(movimientoId).map(MovimientoEntity::aDominio);
    }

    @Override
    public Optional<Movimiento> ultimoDe(String numeroCuenta) {
        return jpa.findFirstByNumeroCuentaOrderByIdDesc(numeroCuenta)
                .map(MovimientoEntity::aDominio);
    }

    @Override
    public Pagina<Movimiento> listar(String numeroCuenta, int pagina, int tamano) {
        Page<MovimientoEntity> resultado = jpa.findByNumeroCuenta(
                numeroCuenta, PageRequest.of(pagina, tamano, Sort.by("id")));
        return new Pagina<>(
                resultado.map(MovimientoEntity::aDominio).getContent(),
                pagina, tamano, resultado.getTotalElements());
    }

    @Override
    public List<Movimiento> entre(
            List<String> numerosCuenta, OffsetDateTime desde, OffsetDateTime antesDe) {
        return numerosCuenta.isEmpty()
                ? List.of()
                : jpa.entre(numerosCuenta, desde, antesDe).stream()
                        .map(MovimientoEntity::aDominio)
                        .toList();
    }
}
