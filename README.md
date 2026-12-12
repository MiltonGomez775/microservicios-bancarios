# Microservicios bancarios

Dos microservicios en Java 21 y Spring Boot, con arquitectura limpia.

| Servicio | Puerto | Responsabilidad |
|---|---|---|
| `clientes-service` | 8081 | Persona y Cliente |
| `cuentas-service` | 8082 | Cuenta y Movimiento |

Infraestructura: PostgreSQL (puerto 5433 en el equipo) y Kafka (9092).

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

## Probar con Postman

Importa `postman/microservicios-bancarios.postman_collection.json` y ejecuta la colección
completa y en orden (*Run collection*). Crea los clientes, cuentas y movimientos del enunciado,
así que necesita que no existan: para repetirla, `docker compose down -v` y vuelve a levantar.

## Datos de ejemplo

`BaseDatos.sql` crea el esquema y un cliente de demostración, distinto de los del enunciado:

- Usuario `1799999999`, contraseña `1234`, `clienteId` `de000000-0000-4000-8000-000000000001`.
- Cuentas `900001` (con dos movimientos de febrero de 2022) y `900002`.

Con el token de ese cliente o del administrador:
`GET http://localhost:8082/api/reportes?fecha=2022-02-01,2022-02-28&cliente=de000000-0000-4000-8000-000000000001`

## Compilar y probar

```bash
./gradlew build
```

- **Unitarias:** dominio (`ClienteTest`, `CuentaTest`), casos de uso y reglas de arquitectura.
- **Integración:** `EstadoCuentaIntegracionTest` levanta PostgreSQL y Kafka con Testcontainers y
  recorre evento de cliente, cuenta, movimientos, saldo y reporte. Necesita Docker abierto; sin
  Docker se omite (aparece como `skipped`).

**Cobertura:** `./gradlew build` genera con JaCoCo el informe de cada servicio en
`<servicio>/build/reports/jacoco/test/html/index.html`.

Solo la de integración:

```bash
./gradlew :cuentas-service:test --tests '*IntegracionTest'
```

## Autenticación

`POST /api/auth/login` con `{"usuario": "...", "contrasena": "..."}` devuelve el token.
Envíalo como `Authorization: Bearer <token>`. El usuario administrador y su clave de
desarrollo están en `.env.example`. La colección de Postman hace el login sola:
ejecútala completa y en orden.
Puedes importar además `postman/local.postman_environment.json` y seleccionarlo como
environment; es opcional, la colección ya trae esas variables.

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

### Problema conocido en Windows

Si la ruta del usuario o del proyecto tiene tildes, `./gradlew` puede fallar.
En PowerShell, antes de compilar:

```powershell
$env:JAVA_TOOL_OPTIONS='-Djdk.net.unixdomain.tmpdir=C:\Users\Public -Dfile.encoding=COMPAT'
```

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
  y no se guarda nada.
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
## Cambios de esquema

`BaseDatos.sql` solo se ejecuta con la base vacía. Si cambió:
`docker compose down -v` (borra los datos) y vuelve a levantar.
