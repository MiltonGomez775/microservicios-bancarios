package com.banco.cuentas.application.port.in;

import com.banco.cuentas.domain.model.ClienteReferencia;
import com.banco.cuentas.domain.model.Cuenta;
import com.banco.cuentas.domain.model.Movimiento;
import java.time.LocalDate;
import java.util.List;

public record EstadoCuenta(
        ClienteReferencia cliente,
        LocalDate desde,
        LocalDate hasta,
        List<DetalleCuenta> cuentas) {

    public record DetalleCuenta(Cuenta cuenta, List<Movimiento> movimientos) {
    }
}
