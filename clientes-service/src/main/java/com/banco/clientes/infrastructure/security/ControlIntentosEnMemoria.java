package com.banco.clientes.infrastructure.security;

import com.banco.clientes.application.port.out.ControlIntentos;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Bloquea un usuario tras varios fallos seguidos. El contador vive en memoria:
 * con varias réplicas habría que moverlo a un almacén compartido.
 */
public class ControlIntentosEnMemoria implements ControlIntentos {

    static final int MAXIMO_FALLOS = 5;
    static final Duration BLOQUEO = Duration.ofMinutes(15);
    private static final int MAXIMO_USUARIOS = 10_000;

    private record Intentos(int fallos, Instant ultimo) {
    }

    private final Map<String, Intentos> registro = new ConcurrentHashMap<>();
    private final Clock reloj;

    public ControlIntentosEnMemoria(Clock reloj) {
        this.reloj = reloj;
    }

    @Override
    public boolean estaBloqueado(String usuario) {
        Intentos intentos = registro.get(usuario);
        return intentos != null && vigente(intentos) && intentos.fallos() >= MAXIMO_FALLOS;
    }

    @Override
    public void registrarFallo(String usuario) {
        if (registro.size() >= MAXIMO_USUARIOS) {
            registro.values().removeIf(intentos -> !vigente(intentos));
        }
        registro.compute(usuario, (clave, previo) -> new Intentos(
                previo != null && vigente(previo) ? previo.fallos() + 1 : 1, reloj.instant()));
    }

    @Override
    public void registrarExito(String usuario) {
        registro.remove(usuario);
    }

    private boolean vigente(Intentos intentos) {
        return intentos.ultimo().plus(BLOQUEO).isAfter(reloj.instant());
    }
}
