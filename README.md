# Microservicios bancarios

Dos microservicios en Java 21 y Spring Boot, con arquitectura limpia.

| Servicio | Puerto | Responsabilidad |
|---|---|---|
| `clientes-service` | 8081 | Persona y Cliente |
| `cuentas-service` | 8082 | Cuenta y Movimiento |

Infraestructura: PostgreSQL (puerto 5433 en el equipo) y Kafka (9092).

## Levantar en Docker

```bash
cp .env.example .env
docker compose up --build -d --wait
```

En PowerShell, `Copy-Item .env.example .env`.

Comprobación: `http://localhost:8081/actuator/health` y
`http://localhost:8082/actuator/health` responden `{"status":"UP"}`.
La colección de Postman está en `postman/`.

Para detener: `docker compose down`. Con `-v` también borra los datos y
`BaseDatos.sql` se ejecuta de nuevo al siguiente arranque.

## Compilar y probar

```bash
./gradlew build
```
