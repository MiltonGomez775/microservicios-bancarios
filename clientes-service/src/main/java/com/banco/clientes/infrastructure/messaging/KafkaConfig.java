package com.banco.clientes.infrastructure.messaging;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** El topic lo crea la infraestructura: este servicio solo puede publicar en él. */
@Configuration
@EnableScheduling
public class KafkaConfig {

    static final String TOPIC = "clientes.eventos";
}
