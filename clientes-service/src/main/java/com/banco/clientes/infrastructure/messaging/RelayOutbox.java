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
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Lleva a Kafka lo pendiente, en orden. Si Kafka no responde, el evento se
 * queda en la tabla y se reintenta: la entrega es "al menos una vez".
 *
 * <p>Cada evento se envía en su propia transacción, así que el bloqueo dura lo
 * que tarda un envío. Con varias réplicas, una espera a la otra: no hay envíos
 * simultáneos del mismo evento ni se altera el orden.
 */
@Component
public class RelayOutbox {

    private static final Logger LOG = LoggerFactory.getLogger(RelayOutbox.class);
    private static final int ESPERA_SEGUNDOS = 10;
    private static final int MAXIMO_POR_CICLO = 50;

    private final OutboxJpaRepository outbox;
    private final KafkaTemplate<String, String> kafka;
    private final TransactionTemplate transaccion;

    RelayOutbox(OutboxJpaRepository outbox, KafkaTemplate<String, String> kafka,
            PlatformTransactionManager gestor) {
        this.outbox = outbox;
        this.kafka = kafka;
        this.transaccion = new TransactionTemplate(gestor);
    }

    @Scheduled(fixedDelayString = "${app.outbox.intervalo}")
    public void enviarPendientes() {
        for (int enviados = 0; enviados < MAXIMO_POR_CICLO; enviados++) {
            if (!Boolean.TRUE.equals(transaccion.execute(estado -> enviarSiguiente()))) {
                return;
            }
        }
    }

    /** @return false si no queda nada o si el envío falló y hay que esperar. */
    private boolean enviarSiguiente() {
        OutboxEntity pendiente = outbox.findFirstByEnviadoEnIsNullOrderById().orElse(null);
        if (pendiente == null) {
            return false;
        }
        try {
            // La clave es el clienteId: sus eventos van a la misma partición y en orden.
            kafka.send(KafkaConfig.TOPIC, pendiente.getClave(), pendiente.getContenido())
                    .get(ESPERA_SEGUNDOS, TimeUnit.SECONDS);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            return false;
        } catch (ExecutionException | TimeoutException | RuntimeException error) {
            LOG.warn("No se pudo publicar en Kafka; se reintentará: {}", error.getClass().getSimpleName());
            return false;
        }
        pendiente.marcarEnviado(OffsetDateTime.now());
        return true;
    }
}
