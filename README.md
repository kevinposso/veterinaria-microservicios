# Sistema de gestión para una clínica veterinaria

Proyecto final de **Desarrollo de Software III**. Sistema para administrar mascotas, veterinarios, citas,
historia clínica, inventario de medicamentos y usuarios de una clínica veterinaria, construido con una
**arquitectura de microservicios** sobre Spring Boot, Spring Cloud y PostgreSQL.

## Tecnologías

| Componente | Versión |
|---|---|
| Java | 17 |
| Spring Boot | 3.5.15 |
| Spring Cloud | 2025.0.3 (Gateway 4.3.5, Netflix Eureka 4.3.3, OpenFeign 4.3.3, CircuitBreaker 3.3.3) |
| PostgreSQL | 16 (imagen `postgres:16-alpine`) |
| Thymeleaf | incluido en Spring Boot 3.5.15 |
| Maven | 3.9.9 (wrapper `mvnw` en cada proyecto) |
| Docker / Docker Compose | Docker Desktop con Compose v2 |

La pareja Spring Boot 3.5.15 + Spring Cloud 2025.0.3 es la que declara el propio BOM de Spring Cloud
(`spring-cloud-dependencies-parent` 4.3.4 → `spring-boot.version` 3.5.15).

## Arquitectura

```mermaid
flowchart LR
    U([Usuario / navegador]) -->|":8080"| FE[frontend-web<br/>Thymeleaf]
    FE -->|"RestClient<br/>GATEWAY_URL"| GW[api-gateway<br/>:8090]

    GW -->|"/api/usuarios/**<br/>lb://ms-usuarios"| MU[ms-usuarios<br/>:8081]
    GW -->|"/api/clinica/**<br/>lb://ms-clinica"| MC[ms-clinica<br/>:8082]
    GW -->|"/api/inventario/**<br/>lb://ms-inventario"| MI[ms-inventario<br/>:8083]

    MC -. "OpenFeign + Circuit Breaker<br/>(pendiente)" .-> MI

    subgraph PG[PostgreSQL :5432 · contenedor único]
        DBU[(db_usuarios)]
        DBC[(db_clinica)]
        DBI[(db_inventario)]
    end

    MU --> DBU
    MC --> DBC
    MI --> DBI

    EU[eureka-server<br/>:8761]
    FE -. registro .-> EU
    GW -. registro y descubrimiento .-> EU
    MU -. registro .-> EU
    MC -. registro .-> EU
    MI -. registro .-> EU
```

- **Descubrimiento de servicios:** todos los servicios se registran en Eureka. El gateway enruta por
  **nombre de servicio** (`lb://ms-clinica`), nunca por IP o puerto fijo.
- **Un solo punto de entrada:** el frontend solo conoce la URL del gateway (`GATEWAY_URL`).
- **Base de datos por servicio:** un único contenedor PostgreSQL con tres bases independientes,
  creadas por `database/init.sql`. Ningún servicio lee la base de otro.
- **Referencias entre servicios:** `historia_clinica.medicamento_id` guarda el id de un medicamento de
  `ms-inventario` sin llave foránea física (vive en otra base de datos).

### Estructura del repositorio

```
eureka-server/      Servidor Eureka
api-gateway/        Spring Cloud Gateway (WebFlux)
ms-usuarios/        Usuarios y autenticación (esqueleto)
ms-clinica/         Mascotas, veterinarios, citas e historia clínica (completo)
ms-inventario/      Medicamentos e inventario (esqueleto)
frontend-web/       Interfaz web con Thymeleaf
database/init.sql   Crea db_usuarios, db_clinica y db_inventario
docs/               Propuesta, documento final y capturas
docker-compose.yml  Orquestación de todo el sistema
TAREAS.md           Trabajo pendiente y reparto del equipo
```

Cada microservicio de negocio es un proyecto Maven independiente con los paquetes
`controller`, `dto`, `service`, `repository`, `entity`, `mapper`, `exception` y `config`.
El frontend usa `controller`, `dto`, `service` (clientes REST), `exception` y `config`.

## Puertos

| Servicio | Puerto | URL |
|---|---|---|
| frontend-web | 8080 | http://localhost:8080 |
| api-gateway | 8090 | http://localhost:8090 |
| eureka-server | 8761 | http://localhost:8761 |
| ms-usuarios | 8081 | http://localhost:8081/api/usuarios/ping |
| ms-clinica | 8082 | http://localhost:8082/api/clinica/ping |
| ms-inventario | 8083 | http://localhost:8083/api/inventario/ping |
| PostgreSQL | 5433 en el host (5432 dentro de Docker) | `jdbc:postgresql://localhost:5433/db_clinica` |

> PostgreSQL se publica en el **5433** del host para no chocar con una instalación local en el 5432.
> Se puede cambiar con la variable `POSTGRES_HOST_PORT` (ver `.env.example`).

## Cómo ejecutar

Requisitos: **Docker Desktop** en ejecución. No hace falta tener Java ni Maven instalados: cada
servicio se compila dentro de Docker (Dockerfile multi-stage).

```bash
docker compose up --build -d
```

La primera vez tarda varios minutos porque descarga las dependencias de Maven. Docker Compose
respeta el orden de arranque con *healthchecks*: PostgreSQL → Eureka → microservicios y gateway → frontend.

```bash
docker compose ps                 # estado (todos deben quedar "healthy")
docker compose logs -f ms-clinica # logs de un servicio
docker compose up --build -d ms-clinica   # recompilar solo un servicio
docker compose down               # detener
docker compose down -v            # detener y BORRAR los datos de PostgreSQL
```

Comprobaciones rápidas:

```bash
curl http://localhost:8090/api/clinica/ping
curl http://localhost:8090/api/clinica/mascotas
```

En http://localhost:8761 deben aparecer **5 instancias**: API-GATEWAY, FRONTEND-WEB, MS-CLINICA,
MS-INVENTARIO y MS-USUARIOS.

### Ejecutar un servicio fuera de Docker (desarrollo)

Con la infraestructura arriba (`docker compose up -d postgres eureka-server api-gateway`):

```bash
cd ms-clinica
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

Los valores por defecto de `application.yml` apuntan a `localhost` (PostgreSQL en 5433, Eureka en 8761).
Toda la configuración se puede sobrescribir con variables de entorno:

| Variable | Uso | Valor por defecto |
|---|---|---|
| `SERVER_PORT` | Puerto del servicio | el de la tabla de puertos |
| `DB_URL` | URL JDBC | `jdbc:postgresql://localhost:5433/db_<servicio>` |
| `DB_USER` / `DB_PASSWORD` | Credenciales de PostgreSQL | `postgres` / `postgres` |
| `EUREKA_URL` | Servidor Eureka | `http://localhost:8761/eureka/` |
| `GATEWAY_URL` | (frontend) URL del gateway | `http://localhost:8090` |

## Endpoints

Todos los endpoints se consumen **a través del gateway** (`http://localhost:8090`).

### ms-clinica (`/api/clinica`)

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/clinica/ping` | Prueba de vida |
| GET | `/api/clinica/resumen` | Totales para el inicio |
| GET / POST | `/api/clinica/mascotas` | Listar / crear mascota |
| GET / PUT / DELETE | `/api/clinica/mascotas/{id}` | Obtener / actualizar / eliminar |
| GET | `/api/clinica/mascotas/{id}/historia` | Historia clínica de la mascota |
| GET / POST | `/api/clinica/veterinarios` | Listar / crear veterinario |
| GET / PUT / DELETE | `/api/clinica/veterinarios/{id}` | Obtener / actualizar / eliminar |
| GET | `/api/clinica/veterinarios/{id}/citas` | Citas del veterinario |
| GET / POST | `/api/clinica/citas` | Listar / crear cita |
| GET / PUT / DELETE | `/api/clinica/citas/{id}` | Obtener / actualizar / eliminar |
| GET | `/api/clinica/citas/veterinario/{veterinarioId}` | Citas por veterinario |
| GET / POST | `/api/clinica/historias` | Listar / crear registro de historia clínica |
| GET / PUT / DELETE | `/api/clinica/historias/{id}` | Obtener / actualizar / eliminar |
| GET | `/api/clinica/historias/mascota/{mascotaId}` | Historia clínica por mascota |

Ejemplos de cuerpo:

```json
// POST /api/clinica/mascotas
{ "nombre": "Max", "especie": "Perro", "raza": "Labrador", "fechaNacimiento": "2020-03-14",
  "nombrePropietario": "Carlos Ruiz", "telefonoPropietario": "3201112233" }

// POST /api/clinica/veterinarios
{ "nombre": "Laura Gómez", "especialidad": "Medicina general", "telefono": "3104567890",
  "correo": "laura.gomez@vetclinica.com" }

// POST /api/clinica/citas   (estado opcional: PROGRAMADA por defecto)
{ "fechaHora": "2026-12-15T09:00:00", "motivo": "Vacunación anual", "estado": "PROGRAMADA",
  "mascotaId": 1, "veterinarioId": 1 }

// POST /api/clinica/historias   (medicamentoId opcional; si se envía, cantidad es obligatoria)
{ "fecha": "2026-12-01", "diagnostico": "Otitis", "tratamiento": "Gotas óticas",
  "medicamentoId": 1, "cantidad": 2, "mascotaId": 1 }
```

Códigos de respuesta:

| Código | Cuándo |
|---|---|
| 200 / 201 / 204 | Consulta, creación (con cabecera `Location`) y eliminación correctas |
| 400 | Validación (`@Valid`), JSON mal formado, fecha o estado inválidos, id no numérico |
| 404 | El recurso (o la mascota/veterinario referenciado) no existe |
| 409 | Eliminar mascota con citas o historia, eliminar veterinario con citas, correo duplicado |

Formato de error:

```json
{
  "timestamp": "2026-12-09T15:12:14",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Datos inválidos",
  "ruta": "/api/clinica/veterinarios",
  "detalles": { "correo": "El correo no tiene un formato válido" }
}
```

### ms-usuarios (`/api/usuarios`) y ms-inventario (`/api/inventario`)

Por ahora solo exponen `GET /ping`. Los endpoints previstos están en [TAREAS.md](TAREAS.md).

## Frontend

| Ruta | Página |
|---|---|
| `/` | Inicio con totales y próximas citas |
| `/mascotas` | Listado, registro, edición y eliminación |
| `/veterinarios` | Listado, registro, edición y eliminación |
| `/citas` | Agenda con filtro por veterinario, registro y edición (selects de mascota y veterinario) |
| `/historias` | Consulta de historia clínica con filtro por mascota |
| `/medicamentos` | En construcción |
| `/login` | En construcción |

Los errores de validación de la API se muestran junto a cada campo del formulario, y los conflictos (409)
como mensaje en la parte superior. Estilos propios en `static/css/estilos.css` (sin CDN).

## Estado de los servicios

| Servicio | Estado |
|---|---|
| eureka-server | ✅ Completo |
| api-gateway | ✅ Completo (rutas por nombre de servicio vía Eureka) |
| ms-clinica | ✅ Completo: 4 entidades, CRUD, validaciones, errores 400/404/409, datos de ejemplo |
| frontend-web | 🟡 Mascotas, veterinarios, citas e inicio completos; historia clínica solo consulta; medicamentos y login en construcción |
| ms-usuarios | 🔴 Esqueleto con `/ping` (ver TAREAS.md) |
| ms-inventario | 🔴 Esqueleto con `/ping` (ver TAREAS.md) |

## Datos de ejemplo

`ms-clinica/src/main/resources/data.sql` carga 4 veterinarios, 4 mascotas, 4 citas y 3 registros de
historia clínica. Se ejecuta en cada arranque pero es **idempotente** (cada `INSERT` usa `WHERE NOT EXISTS`),
no escribe ids a mano y resuelve las llaves foráneas por subconsulta.

## Flujo de trabajo con Git

- Rama principal: `main` (siempre debe compilar y levantar con `docker compose up --build`).
- Cada tarea en su propia rama (`feature/...`) y Pull Request hacia `main` con revisión de otro integrante.
- Mensajes de commit en español con el formato `tipo(alcance): descripción`, por ejemplo
  `feat(inventario): CRUD de medicamentos` o `fix(clinica): validar fecha de la cita`.
