package com.banco.clientes.infrastructure.messaging;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

/** Evento pendiente de enviar. */
@Entity
@Table(name = "outbox")
public class OutboxEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false, length = 50)
    private String clave;

    @Column(nullable = false, updatable = false, length = 2000)
    private String contenido;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;

    @Column(name = "enviado_en")
    private OffsetDateTime enviadoEn;

    protected OutboxEntity() {
    }

    OutboxEntity(String clave, String contenido, OffsetDateTime creadoEn) {
        this.clave = clave;
        this.contenido = contenido;
        this.creadoEn = creadoEn;
    }

    void marcarEnviado(OffsetDateTime cuando) {
        this.enviadoEn = cuando;
    }

    String getClave() {
        return clave;
    }

    String getContenido() {
        return contenido;
    }
}
