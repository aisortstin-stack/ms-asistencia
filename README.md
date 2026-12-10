# ms-asistencia · EventoITCH

Microservicio de **asistencia a eventos** del sistema EventoITCH (ITCH). Registra la entrada de cada inscrito, por QR o de forma manual, y lleva la cuenta de cuántos días del evento asistió.

- **Producción:** https://app-bcdcb331-a898-42bb-be55-b8e08af9829c.cleverapps.io (Clever Cloud)
- **Health:** https://app-bcdcb331-a898-42bb-be55-b8e08af9829c.cleverapps.io/actuator/health
- **Eureka:** se registra como `MS-ASISTENCIA` en https://eventoitch-eureka.onrender.com

## Qué hace

- Registra **una entrada por día** para cada inscripción. Un segundo registro el mismo día se rechaza.
- Acepta dos métodos: `QR` (lo manda ms-qr al escanear el pase) y `MANUAL` (el organizador lo registra desde el pase de lista).
- Antes de registrar, valida con ms-inscripciones que la inscripción exista, coincida con el evento y el usuario, y no esté cancelada.
- Calcula el **total de días** del evento con las fechas reservadas en ms-agenda. Si la agenda cambia, ms-agenda avisa y el total se actualiza.
- Cada persona consulta su propia asistencia. Organizadores y docentes ven la asistencia de un evento.

## Stack

| Tecnología | Versión |
| --- | --- |
| Java | 21 (compila con nivel 17) |
| Spring Boot | 3.3.4 |
| Spring Cloud (Eureka Client, OpenFeign) | 2023.0.3 |
| Spring Security + JJWT | 0.12.6 |
| Spring Data JPA + Hibernate | incluida en Spring Boot |
| Flyway | incluida en Spring Boot |
| MySQL | 8.4 |
| Maven (wrapper) | 3.10.0 |

## Estructura

```
src/main/java/itch/eventotch/asistencia/
├── controller/   endpoints REST (/api/v1/asistencias)
├── service/      reglas de negocio (una entrada por día, días del evento)
├── repository/   acceso a MySQL con Spring Data JPA
├── entity/       Asistencia
├── dto/          objetos de entrada y salida
├── mapper/       entity <-> dto
├── client/       Feign a ms-inscripciones, ms-agenda, ms-autenticacion
├── config/       seguridad por rol, JWT, CORS, reenvío del token en Feign
└── exception/    errores en JSON (status, error, message)
src/main/resources/
├── application.yml   configuración (lee variables de entorno)
└── db/migration/     scripts de Flyway
clevercloud/maven.json  cómo compila Clever Cloud
database-scripts/       script DDL completo de la base
```

## Base de datos

Base propia: `db_asistencia`, con la tabla `asistencias` (una fila por inscripción, `inscripcion_id` único). Flyway la crea sola al arrancar. El script completo está en [`database-scripts/db_asistencia.sql`](database-scripts/db_asistencia.sql).

`inscripcion_id`, `evento_id` y `estudiante_id` son **llaves foráneas lógicas** hacia las bases de ms-inscripciones, ms-eventos y ms-usuarios. Se validan llamando a esos micros por REST.

## Endpoints

Base: `/api/v1/asistencias`. Todas las rutas piden `Authorization: Bearer <token>` de ms-autenticacion.

| Método | Ruta | Descripción | Roles |
| --- | --- | --- | --- |
| POST | `/` | Registrar la entrada del día (QR o MANUAL) | ORGANIZADOR, ADMINISTRADOR |
| GET | `/{id}` | Una asistencia | dueño, ORGANIZADOR, ADMINISTRADOR |
| GET | `/evento/{eventoId}` | Asistencias de un evento | ORGANIZADOR, DOCENTE, ADMINISTRADOR |
| GET | `/estudiante/{estudianteId}` | Asistencias de un usuario | dueño, DOCENTE, ORGANIZADOR, ADMINISTRADOR |
| GET | `/estudiante/{estudianteId}/evento/{eventoId}` | Asistencia de un usuario en un evento | dueño, DOCENTE, ORGANIZADOR, ADMINISTRADOR |
| PATCH | `/evento/{eventoId}/dias` | Actualizar el total de días (lo llama ms-agenda) | ORGANIZADOR, ADMINISTRADOR |
| DELETE | `/{id}` | Eliminar una asistencia | ADMINISTRADOR |

`GET /actuator/health` es público.

## Variables de entorno

| Variable | Qué lleva |
| --- | --- |
| `PORT` | Puerto (local `8089`, Clever Cloud `8080`) |
| `DB_URL` | `jdbc:mysql://HOST:PUERTO/BASE?sslMode=REQUIRED` |
| `DB_USERNAME` / `DB_PASSWORD` | Usuario y contraseña de la base (**secreto**) |
| `JWT_SECRET` | La misma llave que ms-autenticacion (**secreto**) |
| `EUREKA_ENABLED` | `true` para registrarse en Eureka |
| `EUREKA_URL` | `https://eventoitch-eureka.onrender.com/eureka` |
| `EUREKA_HOSTNAME` | Dominio público del micro, sin `https://` |
| `EUREKA_PREFER_IP` / `EUREKA_HTTP` / `EUREKA_HTTPS` | En la nube: `false` / `false` / `true` |
| `AUTH_URL` | URL de ms-autenticacion |
| `AGENDA_URL` | URL de ms-agenda. Vacía: se busca en Eureka |
| `CORS_ORIGENES` | Dominios del frontend separados por coma |
| `JAVA_TOOL_OPTIONS` | `-XX:TieredStopAtLevel=1` (arranque más rápido en la nube) |

Los secretos **nunca** van en el código. En local se ponen en un archivo `local.properties` en la raíz del proyecto, que está en `.gitignore`:

```properties
DB_URL=jdbc:mysql://HOST:PUERTO/db_asistencia?sslMode=REQUIRED
DB_USERNAME=usuario
DB_PASSWORD=********
JWT_SECRET=********
AUTH_URL=https://app-da385a8b-7643-44a4-bbcd-17e19d0061f3.cleverapps.io
AGENDA_URL=https://eventoitch-ms-agenda.onrender.com
```

## Cómo correrlo en local

Requisitos: Java 21 y una base MySQL.

```powershell
git clone https://github.com/aisortstin-stack/ms-asistencia.git
cd ms-asistencia
# crear local.properties con la plantilla de arriba
.\mvnw.cmd spring-boot:run
```

Revisa que responda `{"status":"UP"}` en http://localhost:8089/actuator/health.

## Despliegue en Clever Cloud

1. Create › an application › GitHub › `ms-asistencia`, tipo **Java + Maven**.
2. Agrega el add-on **MySQL** (plan DEV) y copia su host, puerto, base, usuario y contraseña.
3. En Environment variables, captura las de la tabla, con `PORT=8080`.
4. En Domain names, copia la dirección `app-….cleverapps.io` a `EUREKA_HOSTNAME` y da Restart.
5. `clevercloud/maven.json` compila con `package -DskipTests` y arranca `target/ms-asistencia-1.0.0.jar`.

## Parte de EventoITCH

Trabaja junto con [ms-inscripciones](https://github.com/aisortstin-stack/ms-inscripciones), que valida cada inscripción, y [ms-qr](https://github.com/aisortstin-stack/ms-qr), que registra aquí las entradas al escanear un pase.
