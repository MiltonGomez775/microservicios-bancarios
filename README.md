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
- Todavía no se comprueba que el `clienteId` exista: llegará con la comunicación asíncrona.
## Cambios de esquema

`BaseDatos.sql` solo se ejecuta con la base vacía. Si cambió:
`docker compose down -v` (borra los datos) y vuelve a levantar.
