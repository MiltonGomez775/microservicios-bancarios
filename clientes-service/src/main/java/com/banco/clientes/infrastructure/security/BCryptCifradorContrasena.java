package com.banco.clientes.infrastructure.security;

import com.banco.clientes.application.port.out.CifradorContrasena;
import com.banco.clientes.domain.exception.DatoInvalidoException;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/** Hash con sal y coste adaptativo (OWASP A04). */
@Component
public class BCryptCifradorContrasena implements CifradorContrasena {

    private static final int MAXIMO_BYTES_BCRYPT = 72;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    @Override
    public String cifrar(String contrasena) {
        if (contrasena.getBytes(StandardCharsets.UTF_8).length > MAXIMO_BYTES_BCRYPT) {
            throw new DatoInvalidoException("La contraseña es demasiado larga");
        }
        return encoder.encode(contrasena);
    }

    @Override
    public boolean coincide(String contrasena, String contrasenaCifrada) {
        return contrasena.getBytes(StandardCharsets.UTF_8).length <= MAXIMO_BYTES_BCRYPT
                && encoder.matches(contrasena, contrasenaCifrada);
    }
}
