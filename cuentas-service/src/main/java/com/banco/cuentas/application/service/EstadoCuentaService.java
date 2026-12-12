package com.banco.cuentas.application.service;

import com.banco.cuentas.application.port.in.EstadoCuenta;
import com.banco.cuentas.application.port.in.GenerarEstadoCuenta;
import com.banco.cuentas.application.port.in.Solicitante;
import com.banco.cuentas.application.port.out.ClienteReferenciaRepository;
import com.banco.cuentas.application.port.out.CuentaRepository;
import com.banco.cuentas.application.port.out.MovimientoRepository;
import com.banco.cuentas.domain.exception.ClienteNoEncontradoException;
import com.banco.cuentas.domain.exception.DatoInvalidoException;
import com.banco.cuentas.domain.model.ClienteReferencia;
import com.banco.cuentas.domain.model.Cuenta;
import com.banco.cuentas.domain.model.Movimiento;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class EstadoCuentaService implements GenerarEstadoCuenta {

    private static final int MAXIMO_DIAS = 366;

    private final ClienteReferenciaRepository clientes;
    private final CuentaRepository cuentas;
    private final MovimientoRepository movimientos;
    private final ZoneId zona;

    public EstadoCuentaService(ClienteReferenciaRepository clientes, CuentaRepository cuentas,
            MovimientoRepository movimientos, ZoneId zona) {
        this.clientes = clientes;
        this.cuentas = cuentas;
        this.movimientos = movimientos;
        this.zona = zona;
    }

    @Override
    public EstadoCuenta generar(
            UUID clienteId, LocalDate desde, LocalDate hasta, Solicitante solicitante) {
        validarRango(desde, hasta);
        if (!solicitante.administrador() && !clienteId.equals(solicitante.clienteId())) {
            throw new ClienteNoEncontradoException();
        }
        ClienteReferencia cliente = clientes.buscar(clienteId)
                .orElseThrow(ClienteNoEncontradoException::new);
        List<Cuenta> propias = cuentas.deCliente(clienteId);
        // Una sola consulta para todas las cuentas: evita el problema N+1.
        Map<String, List<Movimiento>> porCuenta = movimientos
                .entre(propias.stream().map(Cuenta::getNumeroCuenta).toList(),
                        inicioDe(desde), inicioDe(hasta.plusDays(1)))
                .stream()
                .collect(Collectors.groupingBy(Movimiento::getNumeroCuenta));
        return new EstadoCuenta(cliente, desde, hasta, propias.stream()
                .map(cuenta -> new EstadoCuenta.DetalleCuenta(
                        cuenta, porCuenta.getOrDefault(cuenta.getNumeroCuenta(), List.of())))
                .toList());
    }

    private OffsetDateTime inicioDe(LocalDate dia) {
        return dia.atStartOfDay(zona).toOffsetDateTime();
    }

    private static void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new DatoInvalidoException("La fecha inicial no puede ser posterior a la final");
        }
        if (ChronoUnit.DAYS.between(desde, hasta) >= MAXIMO_DIAS) {
            throw new DatoInvalidoException("El rango no puede superar " + MAXIMO_DIAS + " días");
        }
    }
}
