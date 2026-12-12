package com.banco.cuentas.infrastructure.rest;

import com.banco.cuentas.application.port.in.Solicitante;
import java.util.UUID;
import org.springframework.security.core.Authentication;

/** Traduce el token validado al lenguaje de la aplicación. */
final class SolicitanteActual {

    private SolicitanteActual() {
    }

    static Solicitante de(Authentication autenticacion) {
        boolean admin = autenticacion.getAuthorities().stream()
                .anyMatch(rol -> "ROLE_ADMIN".equals(rol.getAuthority()));
        // La identidad sale siempre del token, nunca de un dato enviado por el cliente.
        return admin
                ? Solicitante.admin()
                : Solicitante.cliente(UUID.fromString(autenticacion.getName()));
    }
}
