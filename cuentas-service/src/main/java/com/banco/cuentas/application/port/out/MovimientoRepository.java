package com.banco.cuentas.application.port.out;

import com.banco.cuentas.domain.model.Movimiento;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MovimientoRepository {

    Movimiento guardar(Movimiento movimiento);

    Optional<Movimiento> buscar(UUID movimientoId);

    Optional<Movimiento> ultimoDe(String numeroCuenta);

    Pagina<Movimiento> listar(String numeroCuenta, int pagina, int tamano);

    /** Movimientos de esas cuentas con fecha en [desde, antesDe), en orden cronológico. */
    List<Movimiento> entre(List<String> numerosCuenta, OffsetDateTime desde, OffsetDateTime antesDe);
}
