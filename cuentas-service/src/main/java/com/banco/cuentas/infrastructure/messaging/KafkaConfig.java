package com.banco.cuentas.infrastructure.messaging;

import org.apache.kafka.common.TopicPartition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.ConsumerRecordRecoverer;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
import tools.jackson.core.JacksonException;

/** Los topics los crea la infraestructura, junto con los permisos. */
@Configuration
public class KafkaConfig {

    static final String TOPIC = "clientes.eventos";
    private static final String TOPIC_ERRORES = TOPIC + "-dlt";
    private static final Logger LOG = LoggerFactory.getLogger(KafkaConfig.class);

    /** Reintenta y, si sigue fallando, aparta el mensaje sin frenar a los demás. */
    @Bean
    CommonErrorHandler manejoDeErrores(KafkaTemplate<String, String> kafka) {
        DefaultErrorHandler manejador = new DefaultErrorHandler(
                conAviso(new DeadLetterPublishingRecoverer(kafka,
                        (registro, error) -> new TopicPartition(TOPIC_ERRORES, registro.partition()))),
                new FixedBackOff(1000L, 5));
        // Un mensaje mal formado no mejora reintentando.
        manejador.addNotRetryableExceptions(JacksonException.class);
        return manejador;
    }

    /** Deja rastro para que alguien lo revise, sin escribir el contenido del mensaje. */
    static ConsumerRecordRecoverer conAviso(ConsumerRecordRecoverer apartar) {
        return (registro, error) -> {
            apartar.accept(registro, error);
            LOG.error("EVENTO_EN_DLT: la copia de clientes puede estar desactualizada. "
                            + "Revisar {} (origen {}-{}, offset {}, causa {})",
                    TOPIC_ERRORES, registro.topic(), registro.partition(), registro.offset(),
                    NestedExceptionUtils.getMostSpecificCause(error).getClass().getSimpleName());
        };
    }
}
