package com.banco.cuentas.infrastructure.messaging;

import com.banco.cuentas.application.port.in.SincronizarClientes;
import com.banco.cuentas.domain.model.ClienteReferencia;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ClienteEventoListener {

    private final SincronizarClientes sincronizar;
    private final JsonMapper json;

    ClienteEventoListener(SincronizarClientes sincronizar, JsonMapper json) {
        this.sincronizar = sincronizar;
        this.json = json;
    }

    /** El offset se confirma después de guardar; un fallo provoca reintento. */
    @KafkaListener(topics = KafkaConfig.TOPIC)
    void recibir(String contenido) {
        ClienteEvento evento = json.readValue(contenido, ClienteEvento.class);
        sincronizar.aplicar(new ClienteReferencia(
                evento.clienteId(), evento.nombre(), evento.estado(), evento.version()));
    }
}
