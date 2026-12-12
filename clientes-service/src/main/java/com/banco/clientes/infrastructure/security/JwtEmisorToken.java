package com.banco.clientes.infrastructure.security;

import com.banco.clientes.application.port.out.EmisorToken;
import com.banco.clientes.application.port.out.Token;
import com.banco.clientes.domain.model.Rol;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

@Component
public class JwtEmisorToken implements EmisorToken {

    private final JwtEncoder encoder;
    private final JwtProperties propiedades;

    JwtEmisorToken(JwtEncoder encoder, JwtProperties propiedades) {
        this.encoder = encoder;
        this.propiedades = propiedades;
    }

    @Override
    public Token emitir(String sujeto, Rol rol) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .id(UUID.randomUUID().toString())
                .issuer(propiedades.emisor())
                .audience(List.of(propiedades.audiencia()))
                .subject(sujeto)
                .issuedAt(ahora)
                .expiresAt(ahora.plus(propiedades.duracion()))
                .claim("roles", List.of(rol.name()))
                .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        String valor = encoder.encode(JwtEncoderParameters.from(cabecera, claims)).getTokenValue();
        return new Token(valor, propiedades.duracion().toSeconds());
    }
}
