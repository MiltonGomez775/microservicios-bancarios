package com.banco.clientes.infrastructure.rest;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/** Fecha que acompaña a cada error, en hora de Ecuador y formato ISO 8601. */
public final class FechaError {

    public static final String CAMPO = "fecha";

    private static final ZoneId ZONA = ZoneId.of("America/Guayaquil");

    private FechaError() {
    }

    public static String ahora() {
        return OffsetDateTime.now(ZONA)
                .truncatedTo(ChronoUnit.SECONDS)
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }
}
