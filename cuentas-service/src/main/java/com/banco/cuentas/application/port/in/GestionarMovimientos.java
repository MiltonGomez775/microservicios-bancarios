package com.banco.cuentas.application.port.in;

import com.banco.cuentas.application.port.out.Pagina;
import com.banco.cuentas.domain.model.Movimiento;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public interface GestionarMovimientos {

    /** Si la fecha es nula se usa la actual. */
    Movimiento registrar(String numeroCuenta, BigDecimal valor, OffsetDateTime fecha);

    Movimiento obtener(UUID movimientoId, Solicitante solicitante);

    Pagina<Movimiento> listar(String numeroCuenta, Solicitante solicitante, int pagina, int tamano);

    Movimiento corregir(UUID movimientoId, BigDecimal nuevoValor);
}
