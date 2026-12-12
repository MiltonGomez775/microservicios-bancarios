package com.banco.cuentas.infrastructure.config;

import com.banco.cuentas.application.port.in.GestionarCuentas;
import com.banco.cuentas.application.port.in.GestionarMovimientos;
import com.banco.cuentas.application.port.out.CuentaRepository;
import com.banco.cuentas.application.port.out.MovimientoRepository;
import com.banco.cuentas.application.port.out.Transaccion;
import com.banco.cuentas.application.service.CuentaService;
import com.banco.cuentas.application.service.MovimientoService;
import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CasosDeUsoConfig {

    @Bean
    GestionarCuentas gestionarCuentas(CuentaRepository cuentas, Transaccion transaccion) {
        return new CuentaService(cuentas, transaccion);
    }

    @Bean
    GestionarMovimientos gestionarMovimientos(CuentaRepository cuentas,
            MovimientoRepository movimientos, Transaccion transaccion) {
        return new MovimientoService(
                cuentas, movimientos, transaccion, Clock.system(ZoneId.of("America/Guayaquil")));
    }
}
