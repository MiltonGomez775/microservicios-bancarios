package com.banco.cuentas.infrastructure.security;

import java.util.List;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

/** Este servicio no emite tokens: solo valida los de clientes-service. */
@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class SeguridadConfig {

    private static final String ADMIN = "ADMIN";
    private static final String CLIENTE = "CLIENTE";

    @Bean
    SecurityFilterChain filtros(HttpSecurity http, ErroresSeguridad errores) throws Exception {
        return http
                // Sin cookies ni sesión: el token viaja en la cabecera, no hay CSRF posible.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(cabeceras -> cabeceras.contentSecurityPolicy(
                        csp -> csp.policyDirectives("default-src 'none'; frame-ancestors 'none'")))
                .authorizeHttpRequests(reglas -> reglas
                        .requestMatchers("/actuator/health/**", "/error").permitAll()
                        // El caso de uso limita al cliente a sus propias cuentas.
                        .requestMatchers(HttpMethod.GET, "/api/cuentas/**", "/api/movimientos/**",
                                "/api/reportes")
                        .hasAnyRole(ADMIN, CLIENTE)
                        .requestMatchers("/api/cuentas/**", "/api/movimientos/**").hasRole(ADMIN)
                        .anyRequest().denyAll())
                .oauth2ResourceServer(servidor -> servidor
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(conversorRoles()))
                        .authenticationEntryPoint(errores)
                        .accessDeniedHandler(errores))
                .exceptionHandling(manejo -> manejo
                        .authenticationEntryPoint(errores)
                        .accessDeniedHandler(errores))
                .build();
    }

    private static JwtAuthenticationConverter conversorRoles() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(roles);
        return conversor;
    }

    /** Comprueba firma, expiración, emisor y audiencia. */
    @Bean
    JwtDecoder jwtDecoder(JwtProperties propiedades) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(propiedades.clave())
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<Jwt>(
                JwtValidators.createDefaultWithIssuer(propiedades.emisor()),
                new JwtClaimValidator<List<String>>("aud",
                        audiencias -> audiencias != null
                                && audiencias.contains(propiedades.audiencia()))));
        return decoder;
    }

    @Bean
    UserDetailsService sinUsuariosLocales() {
        return usuario -> {
            throw new UsernameNotFoundException("No hay usuarios locales");
        };
    }
}
