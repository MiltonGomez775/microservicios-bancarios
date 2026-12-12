package com.banco.cuentas.infrastructure.rest;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.banco.cuentas.application.port.out.ClienteReferenciaRepository;
import com.banco.cuentas.application.port.out.CuentaRepository;
import com.banco.cuentas.application.port.out.MovimientoRepository;
import com.banco.cuentas.application.port.out.Transaccion;
import com.banco.cuentas.domain.model.ClienteReferencia;
import com.banco.cuentas.domain.model.Cuenta;
import com.banco.cuentas.domain.model.TipoCuenta;
import com.banco.cuentas.infrastructure.config.CasosDeUsoConfig;
import com.banco.cuentas.infrastructure.security.ErroresSeguridad;
import com.banco.cuentas.infrastructure.security.SeguridadConfig;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Capa REST con la seguridad y los casos de uso reales; solo los repositorios
 * son simulados. No necesita Docker.
 */
@WebMvcTest(
        controllers = {CuentaController.class, MovimientoController.class, ReporteController.class},
        properties = {
            "app.jwt.secreto=" + ApiRestTest.SECRETO,
            "app.jwt.emisor=clientes-service",
            "app.jwt.audiencia=microservicios-bancarios"
        })
@Import({SeguridadConfig.class, ErroresSeguridad.class, CasosDeUsoConfig.class,
        ApiRestTest.SinBaseDeDatos.class})
class ApiRestTest {

    static final String SECRETO = "clave-solo-para-pruebas-de-la-capa-rest-01";

    @TestConfiguration
    static class SinBaseDeDatos {

        @Bean
        Transaccion transaccionDirecta() {
            return new Transaccion() {
                @Override
                public <T> T ejecutar(Supplier<T> bloque) {
                    return bloque.get();
                }
            };
        }
    }

    @Autowired
    private MockMvc api;

    @MockitoBean
    private CuentaRepository cuentas;

    @MockitoBean
    private MovimientoRepository movimientos;

    @MockitoBean
    private ClienteReferenciaRepository clientes;

    private final UUID marianela = UUID.randomUUID();
    private final UUID jose = UUID.randomUUID();

    @BeforeEach
    void datos() {
        Cuenta cuenta = Cuenta.nueva(
                "225487", marianela, TipoCuenta.CORRIENTE, new BigDecimal("100"), true);
        when(cuentas.buscar("225487")).thenReturn(Optional.of(cuenta));
        when(cuentas.buscarParaActualizar("225487")).thenReturn(Optional.of(cuenta));
        when(cuentas.deCliente(marianela)).thenReturn(List.of(cuenta));
        when(clientes.buscar(marianela)).thenReturn(
                Optional.of(new ClienteReferencia(marianela, "Marianela Montalvo", true, 0)));
    }

    @Test
    void unRetiroSinSaldoDevuelve422ConElMensajeExacto() throws Exception {
        api.perform(post("/api/movimientos")
                        .header(HttpHeaders.AUTHORIZATION, bearer("admin", "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroCuenta\":\"225487\",\"valor\":-100.01}"))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail").value("Saldo no disponible"))
                .andExpect(jsonPath("$.codigo").value("SALDO_NO_DISPONIBLE"))
                .andExpect(jsonPath("$.fecha").exists());
    }

    @Test
    void unClienteNoVeLasCuentasDeOtro() throws Exception {
        String deJose = bearer(jose.toString(), "CLIENTE");

        api.perform(get("/api/cuentas/225487").header(HttpHeaders.AUTHORIZATION, deJose))
                .andExpect(status().isNotFound());
        api.perform(get("/api/cuentas/225487")
                        .header(HttpHeaders.AUTHORIZATION, bearer(marianela.toString(), "CLIENTE")))
                .andExpect(status().isOk());
    }

    @Test
    void unClienteNoVeElReporteDeOtro() throws Exception {
        String reporte = "/api/reportes?fecha=2022-02-01,2022-02-28&cliente=" + marianela;

        api.perform(get(reporte)
                        .header(HttpHeaders.AUTHORIZATION, bearer(jose.toString(), "CLIENTE")))
                .andExpect(status().isNotFound());
        api.perform(get(reporte)
                        .header(HttpHeaders.AUTHORIZATION, bearer(marianela.toString(), "CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cliente").value("Marianela Montalvo"));
    }

    @Test
    void sinTokenDevuelve401() throws Exception {
        api.perform(get("/api/cuentas/225487")).andExpect(status().isUnauthorized());
        api.perform(get("/api/reportes?fecha=2022-02-01,2022-02-28&cliente=" + marianela))
                .andExpect(status().isUnauthorized());
        api.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroCuenta\":\"225487\",\"valor\":1}"))
                .andExpect(status().isUnauthorized());
    }

    /** Token firmado igual que el de clientes-service: también se prueba su validación. */
    private static String bearer(String sujeto, String rol) {
        var clave = new SecretKeySpec(SECRETO.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .issuer("clientes-service")
                .audience(List.of("microservicios-bancarios"))
                .subject(sujeto)
                .claim("roles", List.of(rol))
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(300))
                .build();
        return "Bearer " + new NimbusJwtEncoder(new ImmutableSecret<>(clave))
                .encode(JwtEncoderParameters.from(
                        JwsHeader.with(MacAlgorithm.HS256).build(), datos))
                .getTokenValue();
    }
}
