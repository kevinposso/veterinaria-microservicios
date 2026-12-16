# Sistema de gestión para una clínica veterinaria basado en microservicios

Aplicación web para administrar mascotas, veterinarios, citas, historia clínica, inventario de medicamentos
y usuarios de una clínica veterinaria. Está construida con una arquitectura de microservicios sobre
Spring Boot y Spring Cloud (Eureka y Gateway), con PostgreSQL como base de datos y Docker Compose para
levantar todo el sistema con un solo comando.

Proyecto final de Desarrollo de Software III – Universidad del Valle, sede Tuluá. Docente: Mg(c). Juan Pablo Pinillos Reina.

| Integrante | Código |
|---|---|
| Kevin Steven Posso Sánchez | 2380636 |
| Andrés Felipe Velásquez Moreno | 2459534 |
| Juan Manuel Molina | 2459373 |
| Alexander Zamora Sánchez | 2559731 |

---

## 1. Tecnologías y versiones

| Tecnología | Versión |
|---|---|
| Java | 17 |
| Spring Boot | 3.5.15 |
| Spring Cloud | 2025.0.3 (Gateway 4.3.5, Netflix Eureka 4.3.3, OpenFeign 4.3.3, CircuitBreaker 3.3.3) |
| PostgreSQL | 16 (imagen `postgres:16-alpine`) |
| Thymeleaf | 3.1 (incluido en Spring Boot) |
| Maven | 3.9.9 (wrapper `mvnw` en cada proyecto) |
| Docker / Docker Compose | Docker Desktop con Compose v2 |

Spring Boot 3.5.15 y Spring Cloud 2025.0.3 son versiones compatibles: el BOM de Spring Cloud 2025.0.3
está construido sobre Spring Boot 3.5.15.

## 2. Arquitectura

```mermaid
flowchart LR
    U([Navegador]) -->|":8080"| FE[frontend-web<br/>Thymeleaf]
    FE -->|"HTTP (RestClient)"| GW[api-gateway<br/>:8090]

    GW -->|"/api/usuarios/**"| MU[ms-usuarios<br/>:8081]
    GW -->|"/api/clinica/**"| MC[ms-clinica<br/>:8082]
    GW -->|"/api/inventario/**"| MI[ms-inventario<br/>:8083]

    MC -. "OpenFeign + Circuit Breaker" .-> MI

    subgraph PG[PostgreSQL · un contenedor]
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

| Servicio | Puerto | Responsabilidad |
|---|---|---|
| `eureka-server` | 8761 | Registro y descubrimiento de servicios |
| `api-gateway` | 8090 | Punto de entrada único a la API; enruta por nombre de servicio usando Eureka (`lb://...`) |
| `ms-usuarios` | 8081 | Usuarios, roles (ADMIN, RECEPCIONISTA, VETERINARIO) e inicio de sesión |
| `ms-clinica` | 8082 | Mascotas, veterinarios, citas e historia clínica |
| `ms-inventario` | 8083 | Medicamentos y control de stock |
| `frontend-web` | 8080 | Interfaz web; consume la API únicamente a través del gateway |
| `postgres` | 5433 (host) / 5432 (red Docker) | Un contenedor con una base de datos por microservicio |

Principios del diseño:

- **Una base de datos por servicio** (`db_usuarios`, `db_clinica`, `db_inventario`), creadas por
  `database/init.sql`. Ningún servicio accede a la base de otro.
- **Comunicación por el gateway:** el frontend solo conoce la URL del gateway (variable `GATEWAY_URL`).
- **Configuración externa:** URLs, usuarios y contraseñas llegan por variables de entorno; nada queda escrito en el código.
- **Patrón DTO + Service + Repository:** las APIs reciben y devuelven DTOs, nunca entidades JPA.
- **Alcance de seguridad:** la sesión protege las páginas del frontend, pero las APIs REST no tienen autenticación. La configuración actual es para desarrollo académico local; no se debe exponer a Internet.

## 3. Cómo ejecutar

### Requisitos previos

- [Git](https://git-scm.com/downloads)
- [Docker Desktop](https://www.docker.com/products/docker-desktop/) **en ejecución**

No es necesario instalar Java ni Maven: cada servicio se compila dentro de Docker (Dockerfile multi-stage).

### Levantar el sistema

```bash
git clone https://github.com/kevinposso/veterinaria-microservicios.git
cd veterinaria-microservicios
docker compose up --build -d
```

La primera ejecución tarda varios minutos porque descarga imágenes y dependencias de Maven.
Los servicios arrancan en orden gracias a los *healthchecks*: PostgreSQL → Eureka → gateway y microservicios → frontend.

```bash
docker compose ps        # todos los servicios deben aparecer como "healthy"
```

### Detener

```bash
docker compose down      # detiene los contenedores y conserva los datos
docker compose down -v   # detiene y BORRA la base de datos (al volver a levantar se cargan los datos de ejemplo)
```

Otros comandos útiles:

```bash
docker compose logs -f ms-clinica          # ver los logs de un servicio
docker compose up --build -d ms-clinica    # recompilar y reiniciar un solo servicio
```

## 4. URLs para probar

| Qué | URL / conexión |
|---|---|
| Aplicación web | http://localhost:8080 |
| Panel de Eureka (deben verse 5 servicios) | http://localhost:8761 |
| API Gateway | http://localhost:8090 (por ejemplo http://localhost:8090/api/clinica/mascotas) |
| PostgreSQL | `localhost:5433` · usuario `postgres` · contraseña `postgres` (solo desarrollo) |

Bases de datos: `db_usuarios`, `db_clinica` y `db_inventario`. Ejemplo de conexión:

```bash
docker exec -it vet-postgres psql -U postgres -d db_clinica
```

> PostgreSQL se publica en el puerto **5433** del equipo para no chocar con una instalación local en el 5432.
> Se puede cambiar con la variable `POSTGRES_HOST_PORT` (ver `.env.example`).

### Credenciales de prueba

La aplicación web pide iniciar sesión. `ms-usuarios` carga estos usuarios al arrancar (`data.sql`),
con la contraseña ya cifrada con BCrypt:

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | `admin@vetclinica.com` | `Admin123*` |
| RECEPCIONISTA | `recepcion@vetclinica.com` | `Recepcion123*` |
| VETERINARIO | `laura.gomez@vetclinica.com` | `Veterinario123*` |

Solo el rol **ADMIN** ve y usa la administración de usuarios (`/usuarios`).

## 5. Modelo de datos

### ms-clinica

```mermaid
erDiagram
    MASCOTA ||--o{ CITA : "tiene"
    VETERINARIO ||--o{ CITA : "atiende"
    MASCOTA ||--o{ HISTORIA_CLINICA : "registra"

    MASCOTA {
        bigint id PK
        varchar nombre
        varchar especie
        varchar raza
        date fecha_nacimiento
        varchar nombre_propietario
        varchar telefono_propietario
    }
    VETERINARIO {
        bigint id PK
        varchar nombre
        varchar especialidad
        varchar telefono
        varchar correo UK
    }
    CITA {
        bigint id PK
        timestamp fecha_hora
        varchar motivo
        varchar estado "PROGRAMADA | ATENDIDA | CANCELADA"
        bigint mascota_id FK
        bigint veterinario_id FK
    }
    HISTORIA_CLINICA {
        bigint id PK
        date fecha
        varchar diagnostico
        varchar tratamiento
        bigint medicamento_id "referencia a ms-inventario"
        int cantidad
        bigint mascota_id FK
    }
```

| Tabla | Llaves foráneas |
|---|---|
| `mascota` | — |
| `veterinario` | — (`correo` es único) |
| `cita` | `mascota_id` → `mascota(id)`, `veterinario_id` → `veterinario(id)` |
| `historia_clinica` | `mascota_id` → `mascota(id)` |

`historia_clinica.medicamento_id` guarda el id de un medicamento de `ms-inventario`. **No tiene llave
foránea física** porque esa tabla vive en otra base de datos; la consistencia se valida entre servicios.

Reglas de integridad: no se puede eliminar una mascota con citas o historia clínica, ni un veterinario
con citas asignadas (la API responde **409 Conflict**).

Al arrancar, `ms-clinica` carga datos de ejemplo (`data.sql`): 4 veterinarios, 4 mascotas, 4 citas y
3 registros de historia clínica enlazados con medicamentos de `ms-inventario`.

### ms-usuarios y ms-inventario

```mermaid
erDiagram
    USUARIO {
        bigint id PK
        varchar nombre
        varchar correo UK
        varchar contrasena "hash BCrypt"
        varchar rol "ADMIN | RECEPCIONISTA | VETERINARIO"
        boolean activo
    }
    MEDICAMENTO {
        bigint id PK
        varchar nombre
        varchar descripcion
        varchar presentacion
        int stock "mayor o igual a 0"
        numeric precio
        date fecha_vencimiento
    }
```

- `usuario` vive en `db_usuarios`. La contraseña nunca se guarda en texto plano ni se devuelve en la API.
  Un usuario inactivo no puede iniciar sesión.
- `medicamento` vive en `db_inventario`. Al arrancar se cargan 6 medicamentos de ejemplo.

## 6. Endpoints principales

Todos se consumen **a través del gateway** en `http://localhost:8090`.

### ms-clinica — `/api/clinica`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/clinica/ping` | Prueba de funcionamiento |
| GET | `/api/clinica/resumen` | Totales para la página de inicio |
| GET · POST | `/api/clinica/mascotas` | Listar · crear |
| GET · PUT · DELETE | `/api/clinica/mascotas/{id}` | Consultar · actualizar · eliminar |
| GET · POST | `/api/clinica/veterinarios` | Listar · crear |
| GET · PUT · DELETE | `/api/clinica/veterinarios/{id}` | Consultar · actualizar · eliminar |
| GET · POST | `/api/clinica/citas` | Listar · crear |
| GET · PUT · DELETE | `/api/clinica/citas/{id}` | Consultar · actualizar · eliminar |
| GET | `/api/clinica/citas/veterinario/{veterinarioId}` | Citas de un veterinario |
| GET · POST | `/api/clinica/historias` | Listar · crear registro de historia clínica |
| GET · PUT · DELETE | `/api/clinica/historias/{id}` | Consultar · actualizar · eliminar |
| GET | `/api/clinica/historias/mascota/{mascotaId}` | Historia clínica de una mascota |

Ejemplo:

```bash
curl -X POST http://localhost:8090/api/clinica/citas \
  -H "Content-Type: application/json" \
  -d '{"fechaHora":"2026-12-15T09:00:00","motivo":"Vacunacion anual","mascotaId":1,"veterinarioId":1}'
```

Respuestas: **200/201/204** en operaciones correctas, **400** en validaciones o JSON inválido,
**401** en credenciales inválidas (login), **404** si el recurso no existe, **409** en conflictos de integridad
y **503** si el inventario no está disponible. Los errores tienen siempre el mismo formato:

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

### ms-usuarios — `/api/usuarios`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/usuarios/ping` | Prueba de funcionamiento |
| GET · POST | `/api/usuarios` | Listar · crear usuario |
| GET · PUT · DELETE | `/api/usuarios/{id}` | Consultar · actualizar · eliminar |
| POST | `/api/usuarios/login` | Inicio de sesión: **200** con `{id, nombre, correo, rol}` o **401** |

Al actualizar, si `contrasena` llega vacía se conserva la actual. Un correo repetido responde **409**.

```bash
curl -X POST http://localhost:8090/api/usuarios/login \
  -H "Content-Type: application/json" \
  -d '{"correo":"admin@vetclinica.com","contrasena":"Admin123*"}'
```

### ms-inventario — `/api/inventario`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/inventario/ping` | Prueba de funcionamiento |
| GET · POST | `/api/inventario/medicamentos` | Listar · crear medicamento |
| GET · PUT · DELETE | `/api/inventario/medicamentos/{id}` | Consultar · actualizar · eliminar |
| PUT | `/api/inventario/medicamentos/{id}/descontar` | Descontar stock (**409** si no alcanza) |

Al crear una historia clínica con `medicamentoId`, `ms-clinica` descuenta el stock por **OpenFeign**. Si
`ms-inventario` está caído, el **Circuit Breaker** (Resilience4j) responde **503** y la historia no se guarda.

### Páginas del frontend

| Ruta | Página |
|---|---|
| `/` | Inicio con totales y próximas citas |
| `/mascotas` | Listado, registro, edición y eliminación de mascotas |
| `/veterinarios` | Listado, registro, edición y eliminación de veterinarios |
| `/citas` | Agenda con filtro por veterinario, registro y edición |
| `/historias` | Historia clínica por mascota y registro con medicamento |
| `/medicamentos` | Inventario de medicamentos: listado, registro y eliminación |
| `/usuarios` | Administración de usuarios (solo ADMIN) |
| `/login` | Inicio de sesión; las demás páginas exigen sesión iniciada |

## 7. Estructura del repositorio

```
veterinaria-microservicios/
├── eureka-server/        Servidor de descubrimiento (Eureka)
├── api-gateway/          Spring Cloud Gateway
├── ms-usuarios/          Microservicio de usuarios
├── ms-clinica/           Microservicio de mascotas, veterinarios, citas e historia clínica
├── ms-inventario/        Microservicio de medicamentos
├── frontend-web/         Aplicación web Thymeleaf
├── database/
│   └── init.sql          Crea db_usuarios, db_clinica y db_inventario
├── docs/
│   ├── propuesta/        Propuesta inicial del proyecto
│   ├── documento-final/  Documento final (PDF)
│   └── capturas/         Capturas de pantalla de las pruebas
├── docker-compose.yml    Orquestación de todos los servicios
├── .env.example          Variables opcionales (puerto y credenciales de PostgreSQL)
├── README.md
└── TAREAS.md             Trabajo pendiente y reparto del equipo
```

Cada microservicio es un proyecto Maven independiente, con su `mvnw`, su `Dockerfile` y esta organización de paquetes:

```
src/main/java/com/veterinaria/<servicio>/
├── controller/   Endpoints REST
├── dto/          Objetos de petición y respuesta
├── service/      Lógica de negocio
├── repository/   Repositorios Spring Data JPA
├── entity/       Entidades JPA
├── mapper/       Conversión entidad ↔ DTO
├── exception/    Excepciones y manejador global de errores
└── config/       Configuración
```

## 8. Estado actual

| Servicio | Estado | Detalle |
|---|---|---|
| `eureka-server` | ✅ Terminado | Registro de los 5 servicios |
| `api-gateway` | ✅ Terminado | Rutas `/api/usuarios/**`, `/api/clinica/**` y `/api/inventario/**` |
| `ms-clinica` | ✅ Terminado | CRUD de mascotas, veterinarios, citas e historias; validaciones, manejo de errores, datos de ejemplo y conexión a inventario con OpenFeign/Resilience4j |
| `frontend-web` | ✅ Terminado | Inicio de sesión, inicio, mascotas, veterinarios, citas, historia clínica, medicamentos y usuarios |
| `ms-usuarios` | ✅ Terminado | CRUD de usuarios, roles, login con BCrypt, validaciones, pruebas unitarias y datos de ejemplo |
| `ms-inventario` | ✅ Terminado | CRUD de medicamentos, descuento de stock y datos de ejemplo; `ms-clinica` lo consume con OpenFeign y Circuit Breaker |

El trabajo pendiente, su reparto y el flujo de Git del equipo están en **[TAREAS.md](TAREAS.md)**.
