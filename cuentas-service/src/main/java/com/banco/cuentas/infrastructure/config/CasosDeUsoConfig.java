package com.banco.cuentas.infrastructure.config;

import com.banco.cuentas.application.port.in.GenerarEstadoCuenta;
import com.banco.cuentas.application.port.in.GestionarCuentas;
import com.banco.cuentas.application.port.in.GestionarMovimientos;
import com.banco.cuentas.application.port.in.SincronizarClientes;
import com.banco.cuentas.application.port.out.ClienteReferenciaRepository;
import com.banco.cuentas.application.port.out.CuentaRepository;
import com.banco.cuentas.application.port.out.MovimientoRepository;
import com.banco.cuentas.application.port.out.Transaccion;
import com.banco.cuentas.application.service.CuentaService;
import com.banco.cuentas.application.service.EstadoCuentaService;
import com.banco.cuentas.application.service.MovimientoService;
import com.banco.cuentas.application.service.SincronizacionClientesService;
import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CasosDeUsoConfig {

    @Bean
    GestionarCuentas gestionarCuentas(CuentaRepository cuentas, Transaccion transaccion,
            ClienteReferenciaRepository clientes) {
        return new CuentaService(cuentas, transaccion, clientes);
    }

    @Bean
    GestionarMovimientos gestionarMovimientos(CuentaRepository cuentas,
            MovimientoRepository movimientos, Transaccion transaccion) {
        return new MovimientoService(
                cuentas, movimientos, transaccion, Clock.system(ZoneId.of("America/Guayaquil")));
    }

    @Bean
    SincronizarClientes sincronizarClientes(
            ClienteReferenciaRepository clientes, Transaccion transaccion) {
        return new SincronizacionClientesService(clientes, transaccion);
    }

    @Bean
    GenerarEstadoCuenta generarEstadoCuenta(ClienteReferenciaRepository clientes,
            CuentaRepository cuentas, MovimientoRepository movimientos) {
        return new EstadoCuentaService(
                clientes, cuentas, movimientos, ZoneId.of("America/Guayaquil"));
    }
}
