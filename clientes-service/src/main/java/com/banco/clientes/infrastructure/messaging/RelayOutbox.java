package com.banco.clientes.infrastructure.messaging;

import java.time.OffsetDateTime;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lleva a Kafka lo pendiente, en orden. Si Kafka no responde, el evento se
 * queda en la tabla y se reintenta: la entrega es "al menos una vez".
 */
@Component
public class RelayOutbox {

    private static final Logger LOG = LoggerFactory.getLogger(RelayOutbox.class);
    private static final int ESPERA_SEGUNDOS = 10;

    private final OutboxJpaRepository outbox;
    private final KafkaTemplate<String, String> kafka;

    RelayOutbox(OutboxJpaRepository outbox, KafkaTemplate<String, String> kafka) {
        this.outbox = outbox;
        this.kafka = kafka;
    }

    @Scheduled(fixedDelayString = "${app.outbox.intervalo}")
    @Transactional
    public void enviarPendientes() {
        for (OutboxEntity pendiente : outbox.findTop50ByEnviadoEnIsNullOrderById()) {
            try {
                // La clave es el clienteId: sus eventos van a la misma partición y en orden.
                kafka.send(KafkaConfig.TOPIC, pendiente.getClave(), pendiente.getContenido())
                        .get(ESPERA_SEGUNDOS, TimeUnit.SECONDS);
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                return;
            } catch (ExecutionException | TimeoutException | RuntimeException error) {
                LOG.warn("No se pudo publicar en Kafka; se reintentará: {}", error.getClass().getSimpleName());
                return;
            }
            pendiente.marcarEnviado(OffsetDateTime.now());
        }
    }
}
