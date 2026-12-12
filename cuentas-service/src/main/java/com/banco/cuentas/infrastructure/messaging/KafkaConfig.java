package com.banco.cuentas.infrastructure.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
import tools.jackson.core.JacksonException;

@Configuration
public class KafkaConfig {

    static final String TOPIC = "clientes.eventos";
    private static final String TOPIC_ERRORES = TOPIC + "-dlt";

    @Bean
    NewTopic topicErrores() {
        return TopicBuilder.name(TOPIC_ERRORES).partitions(3).replicas(1).build();
    }

    /** Reintenta y, si sigue fallando, aparta el mensaje sin frenar a los demás. */
    @Bean
    CommonErrorHandler manejoDeErrores(KafkaTemplate<String, String> kafka) {
        DefaultErrorHandler manejador = new DefaultErrorHandler(
                new DeadLetterPublishingRecoverer(kafka,
                        (registro, error) -> new org.apache.kafka.common.TopicPartition(
                                TOPIC_ERRORES, registro.partition())),
                new FixedBackOff(1000L, 5));
        // Un mensaje mal formado no mejora reintentando.
        manejador.addNotRetryableExceptions(JacksonException.class);
        return manejador;
    }
}
