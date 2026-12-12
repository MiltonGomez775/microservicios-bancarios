# Microservicios bancarios

[![CI](https://github.com/MiltonGomez775/microservicios-bancarios/actions/workflows/ci.yml/badge.svg)](https://github.com/MiltonGomez775/microservicios-bancarios/actions/workflows/ci.yml)

Dos microservicios en Java 21 y Spring Boot, con arquitectura limpia.

| Servicio | Puerto | Responsabilidad |
|---|---|---|
| `clientes-service` | 8081 | Persona y Cliente |
| `cuentas-service` | 8082 | Cuenta y Movimiento |

Infraestructura: PostgreSQL (puerto 5433 en el equipo) y Kafka (9092).

## Inicio rápido

Los comandos son para bash (en Windows, Git Bash). Primero levanta el proyecto:

```bash
cp .env.example .env
docker compose up --build -d --wait
```

Todos los endpoints de `/api` exigen un JWT, salvo el login. Ejecuta los pasos en la misma
terminal y con la base recién creada (el cliente y la cuenta del ejemplo no deben existir).

```bash
# 1. Login de administrador
TOKEN=$(curl -s -X POST http://localhost:8081/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"usuario":"admin","contrasena":"Admin#Local2026"}' \
  | sed -E 's/.*"accessToken":"([^"]+)".*/\1/')

# 2. Crear un cliente
CLIENTE=$(curl -s -X POST http://localhost:8081/api/clientes \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"nombre":"Ana Torres","genero":"FEMENINO","edad":28,"identificacion":"1755555550",
       "direccion":"Quito","telefono":"0990000000","contrasena":"4321","estado":true}' \
  | sed -E 's/.*"clienteId":"([^"]+)".*/\1/')

# El cliente llega a cuentas-service por Kafka: tarda un instante
sleep 3

# 3. Crear una cuenta
curl -si -w '\n' -X POST http://localhost:8082/api/cuentas \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"numeroCuenta":"700100","clienteId":"'"$CLIENTE"'","tipo":"AHORROS",
       "saldoInicial":100,"estado":true}'

# 4. Depósito (valor positivo). La fecha es opcional
curl -si -w '\n' -X POST http://localhost:8082/api/movimientos \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"numeroCuenta":"700100","valor":200,"fecha":"2026-01-15T10:00:00-05:00"}'

# 5. Retiro (valor negativo)
curl -si -w '\n' -X POST http://localhost:8082/api/movimientos \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"numeroCuenta":"700100","valor":-50,"fecha":"2026-01-16T10:00:00-05:00"}'

# 6. Retiro sin fondos: responde 422 "Saldo no disponible"
curl -si -w '\n' -X POST http://localhost:8082/api/movimientos \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"numeroCuenta":"700100","valor":-1000}'

# 7. Estado de cuenta
curl -si -w '\n' -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8082/api/reportes?fecha=2026-01-01,2026-01-31&cliente=$CLIENTE"
```

### Ejemplos de respuesta

Login (token recortado):

```json
{"accessToken":"eyJhbGciOiJIUzI1NiJ9...","tipo":"Bearer","expiraEnSegundos":900}
```

Estado de cuenta de Marianela Montalvo después de ejecutar la colección de Postman:
`GET /api/reportes?fecha=2022-02-01,2022-02-28&cliente=a1000000-0000-4000-8000-000000000002`

```json
{
  "clienteId": "a1000000-0000-4000-8000-000000000002",
  "cliente": "Marianela Montalvo",
  "desde": "2022-02-01",
  "hasta": "2022-02-28",
  "cuentas": [
    {
      "numeroCuenta": "225487",
      "tipo": "CORRIENTE",
      "estado": true,
      "saldoInicial": 100.00,
      "saldoDisponible": 700.00,
      "movimientos": [
        {
          "fecha": "2022-02-10T10:00:00-05:00",
          "tipo": "DEPOSITO",
          "movimiento": 600.00,
          "saldoDisponible": 700.00
        }
      ]
    },
    {
      "numeroCuenta": "496825",
      "tipo": "AHORROS",
      "estado": true,
      "saldoInicial": 540.00,
      "saldoDisponible": 0.00,
      "movimientos": [
        {
          "fecha": "2022-02-08T10:00:00-05:00",
          "tipo": "RETIRO",
          "movimiento": -540.00,
          "saldoDisponible": 0.00
        }
      ]
    }
  ]
}
```

Retiro sin fondos, `422` en formato `ProblemDetail`:

```json
{"detail":"Saldo no disponible","instance":"/api/movimientos","status":422,"title":"Unprocessable Content","codigo":"SALDO_NO_DISPONIBLE","fecha":"2026-12-12T17:38:48-05:00"}
```

## Funcionalidades del enunciado

| | Qué pide | Dónde está |
|---|---|---|
| F1 | CRUD de cliente; crear, consultar y actualizar cuentas y movimientos | `/api/clientes`, `/api/cuentas`, `/api/movimientos` |
| F2 | Registro de movimientos y actualización del saldo | `POST /api/movimientos` |
| F3 | Alerta «Saldo no disponible» | Error 422 |
| F4 | Estado de cuenta por fechas y cliente | `GET /api/reportes` |
| F5 | Prueba unitaria de Cliente | `ClienteTest` |
| F6 | Prueba de integración | `EstadoCuentaIntegracionTest` |
| F7 | Despliegue en contenedores | `docker-compose.yml` |

## Arquitectura

```mermaid
flowchart LR
    P[Postman / curl] -->|JWT| C[clientes-service<br/>8081]
    P -->|JWT| Q[cuentas-service<br/>8082]
    C --> DC[(clientes_db)]
    Q --> DQ[(cuentas_db)]
    C -->|eventos de cliente| K[[Kafka<br/>clientes.eventos]]
    K --> Q
```

Cada servicio se divide en `domain` (reglas, sin frameworks), `application` (casos de uso y
puertos) e `infrastructure` (REST, base de datos, Kafka, seguridad). Las pruebas de ArchUnit
comprueban esa separación.

## Levantar en Docker

Requisitos: Docker Desktop (o Docker Engine con Compose v2) y libres los puertos 8081, 8082,
5433 y 9092. No hace falta tener Java instalado.

```bash
git clone https://github.com/MiltonGomez775/microservicios-bancarios.git
cd microservicios-bancarios
cp .env.example .env
docker compose up --build -d --wait
```

En PowerShell, `Copy-Item .env.example .env`. La primera vez tarda unos minutos.

Comprobación: `http://localhost:8081/actuator/health` y
`http://localhost:8082/actuator/health` responden `{"status":"UP"}`.

Para detener: `docker compose down`. Con `-v` también borra los datos y
`BaseDatos.sql` se ejecuta de nuevo al siguiente arranque.

## Datos iniciales

`BaseDatos.sql` crea el esquema y carga los clientes y cuentas del enunciado. Las contraseñas
se guardan como hash BCrypt.

| Cliente | Usuario | Contraseña | `clienteId` | Cuentas |
|---|---|---|---|---|
| José Lema | `1710034065` | `1234` | `a1000000-0000-4000-8000-000000000001` | `478758`, `585545` |
| Marianela Montalvo | `1712345678` | `5678` | `a1000000-0000-4000-8000-000000000002` | `225487`, `496825` |
| Juan Osorio | `1798765432` | `1245` | `a1000000-0000-4000-8000-000000000003` | `495878` |
| Cliente Demo | `1799999999` | `1234` | `de000000-0000-4000-8000-000000000001` | `900001` (con movimientos), `900002` |

## Probar con Postman

Importa `postman/microservicios-bancarios.postman_collection.json` y ejecuta la colección
completa y en orden (*Run collection*). Consulta los clientes y cuentas ya cargados, registra los
movimientos del enunciado y hace las altas y cambios sobre un cliente y una cuenta de prueba.

La colección espera los saldos iniciales: como registra movimientos, para repetirla (o si antes
moviste esas cuentas) ejecuta `docker compose down -v` y vuelve a levantar.

Puedes importar además `postman/local.postman_environment.json` y seleccionarlo como
environment; es opcional, la colección ya trae esas variables.

La validación de los endpoints se hace con Postman, por eso no se usa Karate.

## Compilar y probar

Sin Docker hace falta Java 21.

En Linux y macOS, si `./gradlew` da «permission denied» (pasa al descomprimir un `.zip`), ejecuta
`chmod +x gradlew` o usa `sh gradlew build`.

```bash
./gradlew build
```

Para ejecutar solo una parte:

```bash
./gradlew :clientes-service:test                          # pruebas de clientes-service
./gradlew :cuentas-service:test                           # pruebas de cuentas-service
./gradlew :clientes-service:test --tests '*ClienteTest'   # F5: prueba unitaria de Cliente
./gradlew :cuentas-service:test --tests '*ApiRestTest'    # capa REST (sin Docker)
```

- **Unitarias:** dominio (`ClienteTest`, `CuentaTest`), casos de uso, outbox y reglas de
  arquitectura.
- **Capa REST:** `ApiRestTest` comprueba el 422, el aislamiento entre clientes y el 401. No
  necesita Docker.
- **Integración:** `EstadoCuentaIntegracionTest` levanta PostgreSQL y Kafka con Testcontainers y
  recorre evento de cliente, cuenta, movimientos, saldo y reporte. Necesita Docker abierto; sin
  Docker se omite (aparece como `skipped`).

GitHub Actions ejecuta `./gradlew build` en cada push y pull request.

**Cobertura:** `./gradlew build` genera con JaCoCo el informe de cada servicio en
`<servicio>/build/reports/jacoco/test/html/index.html`.

Solo la de integración:

```bash
./gradlew :cuentas-service:test --tests '*IntegracionTest'
```

## Autenticación

`POST /api/auth/login` con `{"usuario": "...", "contrasena": "..."}` devuelve el token.
Envíalo como `Authorization: Bearer <token>`. El usuario administrador y su clave de
desarrollo están en `.env.example`.

Contraseñas de clientes: de 4 a 64 caracteres, para admitir las del enunciado (`1234`, `5678`,
`1245`). En producción se exigiría una política más fuerte.

Todas las respuestas de error usan `ProblemDetail` e incluyen `fecha` (hora de Ecuador).

## API de clientes

Base: `http://localhost:8081/api/clientes`

| Verbo | Ruta | Acción |
|---|---|---|
| POST | `/api/clientes` | Crear |
| GET | `/api/clientes?pagina=0&tamano=20` | Listar |
| GET | `/api/clientes/{clienteId}` | Obtener |
| PUT | `/api/clientes/{clienteId}` | Reemplazar |
| PATCH | `/api/clientes/{clienteId}` | Cambiar solo los campos enviados |
| DELETE | `/api/clientes/{clienteId}` | Desactivar (borrado lógico, `estado=false`) |

Controles de seguridad y pendientes: [docs/SEGURIDAD.md](docs/SEGURIDAD.md).

## API de cuentas y movimientos

Base: `http://localhost:8082/api`. Usa el mismo token que entrega `clientes-service`.

| Verbo | Ruta | Acción |
|---|---|---|
| POST, GET | `/cuentas` | Crear y listar (`?clienteId=`) |
| GET, PUT, PATCH | `/cuentas/{numeroCuenta}` | Consultar y cambiar tipo o estado |
| POST | `/movimientos` | Registrar: valor positivo deposita, negativo retira |
| GET | `/movimientos?numeroCuenta=` | Listar los de una cuenta |
| GET, PUT | `/movimientos/{movimientoId}` | Consultar y corregir |

Reglas:

- Si un retiro o una corrección deja el saldo en negativo, responde 422 con `Saldo no disponible`
  y el código `SALDO_NO_DISPONIBLE`, y no se guarda nada. Un retiro que deja el saldo en 0 sí
  se permite. Ejemplo (retirar 0.01 de la cuenta `495878`, que tiene saldo 0):

  ```json
  {"detail":"Saldo no disponible","instance":"/api/movimientos","status":422,"title":"Unprocessable Content","codigo":"SALDO_NO_DISPONIBLE","fecha":"2026-12-12T17:38:48-05:00"}
  ```
- El saldo solo cambia con movimientos; la fila de la cuenta se bloquea para que dos
  operaciones simultáneas no la descuadren.
- Solo se puede corregir el último movimiento de una cuenta; se guarda el valor original.
- No hay borrado: las cuentas se desactivan con `estado=false`.
- El rol `CLIENTE` solo consulta sus propias cuentas y movimientos.
- Solo se abren cuentas a clientes que existen y están activos; si no, responde 422.

## Comunicación asíncrona

`cuentas-service` no llama a `clientes-service`: recibe sus cambios por Kafka (topic `clientes.eventos`).

1. Al crear o cambiar un cliente, se guardan juntos el cliente y el evento (tabla `outbox`).
2. Un proceso publica los pendientes cada 500 ms. Si Kafka está caído, se envían al volver.
3. `cuentas-service` guarda una copia (`cliente_referencia`). Ignora eventos repetidos o atrasados.
4. Un mensaje que no se puede procesar va a `clientes.eventos-dlt` y deja un log `EVENTO_EN_DLT`.

Kafka pide usuario y clave (SASL). `clientes` solo publica, `cuentas` solo lee y escribe en la
cola de errores, y el contenedor `kafka-init` crea los topics y los permisos (`kafka/init.sh`).
Las claves están en `.env` (`KAFKA_*_PASSWORD`, ver `.env.example`).

La consistencia es eventual: un cliente recién creado tarda un instante en estar disponible.

## Reporte de estado de cuenta

`GET http://localhost:8082/api/reportes?fecha=2022-02-01,2022-02-28&cliente={clienteId}`

Devuelve las cuentas del cliente con su saldo y los movimientos del rango (fechas inclusivas,
hora de Ecuador, máximo 366 días). `ADMIN` consulta cualquiera; `CLIENTE`, solo el suyo.

## Decisiones de diseño

- **Una base de datos por servicio:** cada uno es dueño de sus datos; `cuentas-service` guarda una
  copia mínima del cliente (id, nombre y estado).
- **Kafka con outbox y cola de errores:** el cambio y su evento se guardan en la misma
  transacción, así que no se pierde si Kafka está caído. Lo que no se puede procesar se aparta.
- **422 para saldo insuficiente:** la petición está bien formada, pero una regla del negocio la
  impide.
- **Saldo no disponible (F3):** la regla vive en el dominio (`Cuenta`), un manejador central
  traduce la excepción a 422 y el código `SALDO_NO_DISPONIBLE` permite a quien consume la API
  no depender del texto.
- **JWT:** `clientes-service` lo emite y `cuentas-service` solo lo valida, sin sesiones ni
  llamadas entre servicios.
- **Borrado lógico de clientes:** se conserva el historial de sus cuentas.
- **Reporte anidado (cliente, cuentas, movimientos):** el enunciado deja el formato a criterio. Así
  no se repiten los datos del cliente y la cuenta en cada movimiento, y aparecen también las
  cuentas sin movimientos.

## Rendimiento, escalabilidad y resiliencia

Lo que ya hay:

- **Bloqueo de la fila de la cuenta** al registrar o corregir un movimiento.
- **Reporte sin N+1:** los movimientos de todas las cuentas se leen en una sola consulta.
- **Paginación** en los listados, con máximo de 100.
- **Outbox** con entrega «al menos una vez». Cada evento se envía en su propia transacción y
  con la fila bloqueada, así que varias réplicas no envían a la vez el mismo evento.
- **Reintentos y cola de errores (DLT)** en el consumidor.
- **Consumidor idempotente:** ignora eventos repetidos o atrasados según su versión.

Limitaciones conocidas:

- El contador de intentos de login vive en memoria: no se comparte entre réplicas.
- La tabla `outbox` no se depura.
- Falta TLS en HTTP y en Kafka.
- El outbox publica de uno en uno: con varias réplicas de `clientes-service` no publica más rápido,
  porque una espera a la otra. No se usa `SKIP LOCKED` porque otra réplica podría adelantar
  eventos posteriores y romper el orden.
- El estado del cliente se comprueba al abrir una cuenta, no al registrar un movimiento.

## Notas

### Cambios de esquema

`BaseDatos.sql` solo se ejecuta con la base vacía. Si cambió:
`docker compose down -v` (borra los datos) y vuelve a levantar.

### Problema conocido en Windows

Si la ruta del usuario o del proyecto tiene tildes, `./gradlew` puede fallar.
En PowerShell, antes de compilar:

```powershell
$env:JAVA_TOOL_OPTIONS='-Djdk.net.unixdomain.tmpdir=C:\Users\Public -Dfile.encoding=COMPAT'
```
