# Seguridad (OWASP Top 10:2025)

Estado de los dos servicios. `clientes-service` emite el token y `cuentas-service` solo lo valida.

## Autenticación y permisos

`POST /api/auth/login` entrega un JWT (HS256, 15 minutos) con emisor, audiencia y rol.

| Rol | Puede |
|---|---|
| `ADMIN` | Administrar todos los clientes |
| `CLIENTE` | Consultar solo su registro, sus cuentas, sus movimientos y su reporte |

El administrador se define con `ADMIN_USER` y `ADMIN_PASSWORD`. El cliente entra con su identificación.

| Riesgo | Aplicado | Pendiente |
|---|---|---|
| A01 Control de acceso | Roles; un cliente solo ve lo suyo; identificador UUID; todo lo no declarado se deniega. | |
| A02 Configuración insegura | Cabeceras defensivas; Actuator solo expone `health`; contenedor sin root; puertos en `127.0.0.1`. | TLS. |
| A03 Cadena de suministro | Versiones fijadas; Gradle Wrapper. | Análisis de dependencias en el pipeline. |
| A04 Fallos criptográficos | BCrypt (coste 12); la contraseña nunca se devuelve; secreto de 32 bytes o más. | TLS; firma asimétrica (RS256). |
| A05 Inyección | JPA con consultas parametrizadas; validación por lista blanca. | |
| A06 Diseño inseguro | DTOs separados de las entidades; paginación máxima de 100; reporte limitado a 366 días; borrado lógico. | Límite general de peticiones. |
| A07 Autenticación | Bloqueo de 15 minutos tras 5 fallos; mismo mensaje exista o no el usuario. | **La clave del cliente admite 4 caracteres** porque el enunciado usa `1234`; en producción, mínimo 8. MFA, refresh token y revocación. |
| A08 Integridad | Campos desconocidos rechazados; concurrencia optimista; firma del token verificada. | |
| A09 Registro y alertas | No se registran contraseñas, tokens ni cuerpos. | Auditoría y alertas. |
| A10 Manejo de excepciones | Errores `ProblemDetail` sin trazas ni SQL. | |

## Limitaciones conocidas

- Un token ya emitido sigue valiendo hasta que expira, aunque el cliente se desactive.
- El contador de intentos vive en memoria: no se comparte entre réplicas y se pierde al reiniciar.
- Kafka exige usuario por servicio y permisos por topic (ACL), pero sin cifrado: la clave viaja
  en claro dentro de la red local. En producción, TLS (`SASL_SSL`) o mTLS.
- El aviso `EVENTO_EN_DLT` es un log: falta conectarlo a una alerta. Los eventos apartados se
  revisan y reenvían a mano.
- Los eventos llevan solo identificador, nombre y estado. La tabla `outbox` no se depura todavía.
- Si un cliente se desactiva, `cuentas-service` se entera con un pequeño retraso.
- El bloqueo permite que un tercero bloquee temporalmente a un usuario fallando a propósito.

Credenciales: se leen de variables de entorno (`.env`, fuera de Git). Los valores de `.env.example` son solo para desarrollo.
