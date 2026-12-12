package com.banco.clientes.infrastructure.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.transaction.PlatformTransactionManager;

class RelayOutboxTest {

    private final OutboxJpaRepository outbox = mock(OutboxJpaRepository.class);
    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, String> kafka = mock(KafkaTemplate.class);
    private final PlatformTransactionManager gestor = mock(PlatformTransactionManager.class);
    private final RelayOutbox relay = new RelayOutbox(outbox, kafka, gestor);

    private final OutboxEntity primero = new OutboxEntity("a", "uno", OffsetDateTime.now());
    private final OutboxEntity segundo = new OutboxEntity("b", "dos", OffsetDateTime.now());

    @Test
    void enviaEnOrdenConUnaTransaccionPorEvento() {
        when(outbox.findFirstByEnviadoEnIsNullOrderById())
                .thenReturn(Optional.of(primero), Optional.of(segundo), Optional.empty());
        when(kafka.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.completedFuture(null));

        relay.enviarPendientes();

        InOrder orden = Mockito.inOrder(kafka);
        orden.verify(kafka).send("clientes.eventos", "a", "uno");
        orden.verify(kafka).send("clientes.eventos", "b", "dos");
        // Dos envíos y la consulta final que ya no encuentra nada.
        verify(gestor, times(3)).commit(Mockito.any());
    }

    @Test
    void siKafkaFallaSeDetieneYNoMarcaNada() {
        when(outbox.findFirstByEnviadoEnIsNullOrderById()).thenReturn(Optional.of(primero));
        when(kafka.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("caído")));

        relay.enviarPendientes();

        verify(kafka).send("clientes.eventos", "a", "uno");
        verify(kafka, never()).send("clientes.eventos", "b", "dos");
        assertThat(primero).extracting("enviadoEn").isNull();
    }
}
