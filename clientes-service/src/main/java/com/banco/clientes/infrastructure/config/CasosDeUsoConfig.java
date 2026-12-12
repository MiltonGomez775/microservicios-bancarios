package com.banco.clientes.infrastructure.config;

import com.banco.clientes.application.port.in.Autenticar;
import com.banco.clientes.application.port.in.GestionarClientes;
import com.banco.clientes.application.port.out.CifradorContrasena;
import com.banco.clientes.application.port.out.ClienteRepository;
import com.banco.clientes.application.port.out.ControlIntentos;
import com.banco.clientes.application.port.out.EmisorToken;
import com.banco.clientes.application.service.AutenticacionService;
import com.banco.clientes.application.service.ClienteService;
import com.banco.clientes.infrastructure.security.ControlIntentosEnMemoria;
import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CasosDeUsoConfig {

    @Bean
    GestionarClientes gestionarClientes(
            ClienteRepository repositorio, CifradorContrasena cifrador) {
        return new ClienteService(repositorio, cifrador);
    }

    @Bean
    ControlIntentos controlIntentos() {
        return new ControlIntentosEnMemoria(Clock.systemUTC());
    }

    @Bean
    Autenticar autenticar(ClienteRepository repositorio, CifradorContrasena cifrador,
            EmisorToken emisor, ControlIntentos intentos,
            @Value("${app.admin.usuario}") String usuarioAdmin,
            @Value("${app.admin.contrasena}") String contrasenaAdmin) {
        return new AutenticacionService(
                repositorio, cifrador, emisor, intentos, usuarioAdmin, contrasenaAdmin);
    }
}
