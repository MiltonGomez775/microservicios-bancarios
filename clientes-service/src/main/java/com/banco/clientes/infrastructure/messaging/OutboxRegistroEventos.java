package com.banco.clientes.infrastructure.messaging;

import com.banco.clientes.application.port.out.RegistroEventos;
import com.banco.clientes.domain.model.Cliente;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class OutboxRegistroEventos implements RegistroEventos {

    private final OutboxJpaRepository outbox;
    private final JsonMapper json;

    OutboxRegistroEventos(OutboxJpaRepository outbox, JsonMapper json) {
        this.outbox = outbox;
        this.json = json;
    }

    @Override
    public void clienteCambiado(Cliente cliente) {
        ClienteEvento evento = new ClienteEvento(UUID.randomUUID(), cliente.getClienteId(),
                cliente.getNombre(), cliente.isEstado(), cliente.getVersion(), OffsetDateTime.now());
        outbox.save(new OutboxEntity(cliente.getClienteId().toString(),
                json.writeValueAsString(evento), evento.ocurridoEn()));
    }
}
