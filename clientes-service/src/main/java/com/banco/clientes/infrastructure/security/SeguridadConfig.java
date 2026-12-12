package com.banco.clientes.infrastructure.security;

import com.banco.clientes.domain.model.Rol;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.util.List;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class SeguridadConfig {

    private static final String ADMIN = Rol.ADMIN.name();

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
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        // Un cliente solo puede consultar su propio registro (evita IDOR).
                        .requestMatchers(HttpMethod.GET, "/api/clientes/{clienteId}")
                        .access((autenticacion, contexto) -> new AuthorizationDecision(
                                esAdminOElPropio(autenticacion.get(),
                                        contexto.getVariables().get("clienteId"))))
                        .requestMatchers("/api/clientes/**").hasRole(ADMIN)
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

    private static boolean esAdminOElPropio(Authentication autenticacion, String clienteId) {
        boolean admin = autenticacion.getAuthorities().stream()
                .anyMatch(rol -> ("ROLE_" + ADMIN).equals(rol.getAuthority()));
        boolean cliente = autenticacion.getAuthorities().stream()
                .anyMatch(rol -> ("ROLE_" + Rol.CLIENTE.name()).equals(rol.getAuthority()));
        return admin || (cliente && autenticacion.getName().equals(clienteId));
    }

    private static JwtAuthenticationConverter conversorRoles() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(roles);
        return conversor;
    }

    @Bean
    JwtEncoder jwtEncoder(JwtProperties propiedades) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(propiedades.clave()));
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

    /** Evita que Spring Boot cree un usuario por defecto con contraseña aleatoria. */
    @Bean
    UserDetailsService sinUsuariosLocales() {
        return usuario -> {
            throw new UsernameNotFoundException("No hay usuarios locales");
        };
    }
}
