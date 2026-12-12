package com.banco.cuentas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import javax.crypto.spec.SecretKeySpec;
import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Recorre el servicio completo contra PostgreSQL y Kafka reales: evento de
 * cliente, cuenta, movimientos, saldo y reporte. Necesita Docker.
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class EstadoCuentaIntegracionTest {

    private static final String SECRETO = "clave-solo-para-pruebas-de-integracion-0001";

    /** Usa el mismo BaseDatos.sql del despliegue, así también se comprueba el esquema. */
    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine")
            .withCopyFileToContainer(
                    MountableFile.forHostPath(Path.of("..", "BaseDatos.sql")),
                    "/docker-entrypoint-initdb.d/BaseDatos.sql");

    @Container
    static final KafkaContainer KAFKA = new KafkaContainer("apache/kafka:4.1.1");

    @DynamicPropertySource
    static void propiedades(DynamicPropertyRegistry registro) {
        registro.add("spring.datasource.url", () -> "jdbc:postgresql://" + POSTGRES.getHost() + ":"
                + POSTGRES.getMappedPort(5432) + "/cuentas_db");
        registro.add("spring.datasource.username", POSTGRES::getUsername);
        registro.add("spring.datasource.password", POSTGRES::getPassword);
        registro.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
        // Los usuarios y permisos de Kafka son de la infraestructura, no de esta prueba.
        registro.add("spring.kafka.security.protocol", () -> "PLAINTEXT");
        registro.add("KAFKA_PASSWORD", () -> "sin-uso");
        registro.add("app.jwt.secreto", () -> SECRETO);
    }

    @TestConfiguration
    static class Topics {

        @Bean
        NewTopic clientesEventos() {
            return TopicBuilder.name("clientes.eventos").partitions(3).replicas(1).build();
        }
    }

    @Value("${local.server.port}")
    private int puerto;

    @Autowired
    private KafkaTemplate<String, String> kafka;

    private final HttpClient http = HttpClient.newHttpClient();
    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    void delEventoDeClienteAlEstadoDeCuenta() {
        UUID clienteId = UUID.randomUUID();
        String admin = token("admin", "ADMIN");
        kafka.send("clientes.eventos", clienteId.toString(), """
                {"eventoId":"%s","clienteId":"%s","nombre":"Marianela Montalvo",
                 "estado":true,"version":0,"ocurridoEn":"2026-01-01T00:00:00Z"}"""
                .formatted(UUID.randomUUID(), clienteId));

        // La cuenta solo se puede abrir cuando el evento ya llegó.
        String cuenta = """
                {"numeroCuenta":"700001","clienteId":"%s","tipo":"CORRIENTE",
                 "saldoInicial":100,"estado":true}""".formatted(clienteId);
        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                assertThat(post("/api/cuentas", admin, cuenta).statusCode()).isEqualTo(201));

        HttpResponse<String> deposito = post("/api/movimientos", admin,
                "{\"numeroCuenta\":\"700001\",\"valor\":600}");
        assertThat(deposito.statusCode()).isEqualTo(201);
        assertThat(leer(deposito).path("saldo").decimalValue()).isEqualByComparingTo("700");

        HttpResponse<String> sinSaldo = post("/api/movimientos", admin,
                "{\"numeroCuenta\":\"700001\",\"valor\":-800}");
        assertThat(sinSaldo.statusCode()).isEqualTo(422);
        assertThat(leer(sinSaldo).path("detail").asString()).isEqualTo("Saldo no disponible");

        LocalDate hoy = LocalDate.now(ZoneId.of("America/Guayaquil"));
        String reporte = "/api/reportes?fecha=" + hoy + "," + hoy + "&cliente=" + clienteId;
        HttpResponse<String> propio = get(reporte, token(clienteId.toString(), "CLIENTE"));
        assertThat(propio.statusCode()).isEqualTo(200);
        JsonNode detalle = leer(propio).path("cuentas").path(0);
        assertThat(detalle.path("saldoDisponible").decimalValue()).isEqualByComparingTo("700");
        assertThat(detalle.path("movimientos").size()).isEqualTo(1);

        assertThat(get(reporte, token(UUID.randomUUID().toString(), "CLIENTE")).statusCode())
                .isEqualTo(404);
        assertThat(get(reporte, null).statusCode()).isEqualTo(401);
    }

    /** Token como el que emite clientes-service. */
    private static String token(String sujeto, String rol) {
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
        return new NimbusJwtEncoder(new ImmutableSecret<>(clave))
                .encode(JwtEncoderParameters.from(
                        JwsHeader.with(MacAlgorithm.HS256).build(), datos))
                .getTokenValue();
    }

    private HttpResponse<String> get(String ruta, String token) {
        return enviar(peticion(ruta, token).GET());
    }

    private HttpResponse<String> post(String ruta, String token, String cuerpo) {
        return enviar(peticion(ruta, token)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo)));
    }

    private HttpRequest.Builder peticion(String ruta, String token) {
        HttpRequest.Builder peticion =
                HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + ruta));
        return token == null ? peticion : peticion.header("Authorization", "Bearer " + token);
    }

    private HttpResponse<String> enviar(HttpRequest.Builder peticion) {
        try {
            return http.send(peticion.build(), HttpResponse.BodyHandlers.ofString());
        } catch (java.io.IOException error) {
            throw new java.io.UncheckedIOException(error);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(error);
        }
    }

    private JsonNode leer(HttpResponse<String> respuesta) {
        return json.readTree(respuesta.body());
    }
}
