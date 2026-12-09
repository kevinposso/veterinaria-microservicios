# Tareas pendientes

Ya está listo: infraestructura (Eureka, Gateway, PostgreSQL, Docker Compose), `ms-clinica` completo y el
frontend de mascotas, veterinarios, citas e inicio. Ver el estado completo en el [README](README.md).

## Reglas para todos

1. **Antes de empezar:**
   ```bash
   git checkout main
   git pull
   git checkout -b feature/<nombre-de-la-tarea>
   ```
2. **Commits en español**, pequeños y con el formato `tipo(alcance): descripción`
   (`feat`, `fix`, `docs`, `refactor`, `test`, `chore`). Ejemplo: `feat(usuarios): login con BCrypt`.
3. **Pull Request hacia `main`** cuando la tarea funcione con `docker compose up --build`. Otro integrante
   revisa y aprueba antes de hacer *merge*. Nunca hacer `push --force` sobre `main`.
4. **No modificar servicios de otro integrante sin avisar** en el grupo. Si necesitas un cambio en otro
   servicio (por ejemplo, un endpoint nuevo), pídelo o acuérdalo antes.
5. Seguir el patrón de `ms-clinica`: **las APIs reciben y devuelven DTOs** (nunca entidades), con mapper,
   validaciones `@Valid` y un `GlobalExceptionHandler` que devuelva 400/404/409 con el mismo formato de error.
6. Nada de valores quemados: URLs, usuarios y contraseñas por variables de entorno (ver `docker-compose.yml`).
7. Antes del PR, correr todo desde cero:
   ```bash
   docker compose down -v
   docker compose up --build -d
   docker compose ps     # todo "healthy"
   ```

---

## 1. Andrés Felipe Velásquez — ms-usuarios y login

**Rama sugerida:** `feature/ms-usuarios` y luego `feature/frontend-login`

### Archivos donde trabajar
- `ms-usuarios/pom.xml` → agregar `spring-security-crypto` (solo para `BCryptPasswordEncoder`, sin Spring Security completo):
  ```xml
  <dependency>
      <groupId>org.springframework.security</groupId>
      <artifactId>spring-security-crypto</artifactId>
  </dependency>
  ```
- `ms-usuarios/src/main/java/com/veterinaria/usuarios/`
  - `entity/Usuario.java` y `entity/Rol.java` (enum `ADMIN`, `RECEPCIONISTA`, `VETERINARIO`)
  - `repository/UsuarioRepository.java` (`findByCorreoIgnoreCase`, `existsByCorreoIgnoreCase`)
  - `dto/UsuarioRequest.java`, `dto/UsuarioResponse.java` (**sin** la contraseña), `dto/LoginRequest.java`, `dto/LoginResponse.java`, `dto/ErrorResponse.java`
  - `mapper/UsuarioMapper.java`
  - `service/UsuarioService.java`, `service/AuthService.java`
  - `controller/UsuarioController.java`, `controller/AuthController.java`
  - `config/SeguridadConfig.java` → bean `PasswordEncoder` (`new BCryptPasswordEncoder()`)
  - `exception/` → copiar la idea de `ms-clinica/.../exception/GlobalExceptionHandler.java`
- `frontend-web/`: `controller/EnConstruccionController.java` (quitar el método `login`), nuevo
  `controller/LoginController.java`, `service/AuthService.java`, `dto/LoginDto.java`, plantilla `templates/login.html`.

### Entidad `usuario`
`id`, `nombre`, `correo` (único), `contrasena` (hash BCrypt, nunca en texto plano), `rol`, `activo`.

### Endpoints esperados (vía gateway `http://localhost:8090`)
| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/usuarios` | 200 lista |
| GET | `/api/usuarios/{id}` | 200 / 404 |
| POST | `/api/usuarios` | 201 / 400 / 409 (correo duplicado) |
| PUT | `/api/usuarios/{id}` | 200 / 400 / 404 / 409 |
| DELETE | `/api/usuarios/{id}` | 204 / 404 |
| POST | `/api/usuarios/login` | 200 con `{id, nombre, correo, rol}` / 401 credenciales inválidas |

### Frontend
- Pantalla `/login` con correo y contraseña que llama a `POST /api/usuarios/login` usando el `RestClient`
  ya configurado (`config/RestClientConfig.java`).
- Guardar el usuario en la sesión HTTP (`HttpSession`) y mostrar su nombre y rol en la barra lateral
  (`templates/fragments/layout.html`), con opción de cerrar sesión.

### Cómo probar
```bash
curl -X POST http://localhost:8090/api/usuarios -H "Content-Type: application/json" \
  -d '{"nombre":"Admin","correo":"admin@vet.com","contrasena":"Admin123*","rol":"ADMIN"}'
curl -X POST http://localhost:8090/api/usuarios/login -H "Content-Type: application/json" \
  -d '{"correo":"admin@vet.com","contrasena":"Admin123*"}'          # 200
curl -X POST http://localhost:8090/api/usuarios/login -H "Content-Type: application/json" \
  -d '{"correo":"admin@vet.com","contrasena":"otra"}'               # 401
docker exec -it vet-postgres psql -U postgres -d db_usuarios -c "select correo, contrasena from usuario;"
# la contraseña debe verse como $2a$10$...
```

---

## 2. Juan Manuel Molina — ms-inventario, OpenFeign y Circuit Breaker

**Ramas sugeridas:** `feature/ms-inventario`, `feature/clinica-feign-inventario`, `feature/frontend-medicamentos`

### Parte A: ms-inventario
Archivos en `ms-inventario/src/main/java/com/veterinaria/inventario/` siguiendo los paquetes existentes:
`entity/Medicamento.java`, `repository/MedicamentoRepository.java`, `dto/MedicamentoRequest.java`,
`dto/MedicamentoResponse.java`, `dto/DescontarStockRequest.java`, `mapper/MedicamentoMapper.java`,
`service/MedicamentoService.java`, `controller/MedicamentoController.java`, `exception/...`.

Entidad `medicamento`: `id`, `nombre`, `descripcion`, `presentacion`, `stock` (≥ 0), `precio`, `fecha_vencimiento`.

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/inventario/medicamentos` | 200 lista |
| GET | `/api/inventario/medicamentos/{id}` | 200 / 404 |
| POST | `/api/inventario/medicamentos` | 201 / 400 |
| PUT | `/api/inventario/medicamentos/{id}` | 200 / 400 / 404 |
| DELETE | `/api/inventario/medicamentos/{id}` | 204 / 404 |
| PUT | `/api/inventario/medicamentos/{id}/descontar` body `{"cantidad": 2}` | 200 con stock nuevo / 404 / **409 stock insuficiente** |

### Parte B: OpenFeign + Resilience4j en ms-clinica (avisar al grupo: toca `ms-clinica`)
- `ms-clinica/pom.xml`: agregar `spring-cloud-starter-openfeign` y `spring-cloud-starter-circuitbreaker-resilience4j`
  (las versiones las gestiona el BOM de Spring Cloud 2025.0.3, no escribir versión).
- `ClinicaApplication.java`: `@EnableFeignClients`.
- Nuevo `ms-clinica/.../client/InventarioClient.java`:
  `@FeignClient(name = "ms-inventario", fallbackFactory = InventarioClientFallbackFactory.class)` con
  `obtenerMedicamento(id)` y `descontarStock(id, request)`.
- `application.yml` de ms-clinica: `spring.cloud.openfeign.circuitbreaker.enabled: true` y la configuración
  `resilience4j.circuitbreaker.instances...` (ventana, umbral de fallos, tiempo en abierto).
- En `service/HistoriaClinicaService.java` está marcado el punto con un `TODO`: al **crear** una historia con
  `medicamentoId`, llamar a `descontarStock`. Si el inventario responde 404/409, devolver el mismo error al
  cliente; si el servicio está caído (fallback), responder **503** con un mensaje claro y **no** guardar la historia.
- Agregar el manejo de la nueva excepción (503) en `exception/GlobalExceptionHandler.java`.

### Parte C: frontend
- Reemplazar la página "En construcción" de `/medicamentos` (método `medicamentos` en
  `controller/EnConstruccionController.java`) por un `MedicamentoController` con listado, formulario y
  eliminación, copiando el patrón de `controller/MascotaController.java` y `templates/mascotas/`.
- En `templates/historias/lista.html` y `controller/HistoriaClinicaController.java`: agregar el formulario de
  registro de historia clínica con select de mascota y select de medicamento (mostrar el stock disponible),
  y mostrar el nombre del medicamento en lugar de `#id`.

### Cómo probar
```bash
curl http://localhost:8090/api/inventario/medicamentos
curl -X PUT http://localhost:8090/api/inventario/medicamentos/1/descontar \
  -H "Content-Type: application/json" -d '{"cantidad":2}'
# Historia con medicamento: el stock debe bajar
curl -X POST http://localhost:8090/api/clinica/historias -H "Content-Type: application/json" \
  -d '{"fecha":"2026-12-01","diagnostico":"Otitis","tratamiento":"Gotas","medicamentoId":1,"cantidad":2,"mascotaId":1}'
# Circuit breaker: apagar inventario y repetir -> 503 con mensaje del fallback
docker compose stop ms-inventario
docker compose start ms-inventario
```

---

## 3. Alexander Zamora — datos, pruebas y documento final

**Ramas sugeridas:** `feature/datos-ejemplo`, `docs/documento-final`

### Datos de ejemplo
- `ms-usuarios/src/main/resources/data.sql`: al menos un usuario por rol. La contraseña debe ir **ya
  cifrada con BCrypt** (generar el hash una vez, por ejemplo con un test o un `main` que use
  `BCryptPasswordEncoder`) y documentar en el README las credenciales de prueba.
- `ms-inventario/src/main/resources/data.sql`: mínimo 5 medicamentos.
- Seguir el patrón de `ms-clinica/src/main/resources/data.sql`: `INSERT ... SELECT ... WHERE NOT EXISTS`,
  sin ids escritos a mano, y en `application.yml`:
  ```yaml
  spring:
    jpa:
      defer-datasource-initialization: true
    sql:
      init:
        mode: always
        encoding: UTF-8
  ```
- Coordinar con Juan Manuel para enlazar los registros de historia clínica de ejemplo con medicamentos
  (hoy `medicamento_id` está en `NULL` en `ms-clinica/.../data.sql`).

### Pruebas completas
- `docker compose down -v` y `docker compose up --build -d` desde cero.
- Probar con curl o Postman **a través del gateway (8090)** cada endpoint de los tres servicios, incluyendo
  casos de error (400, 404, 409, 401, 503 del circuit breaker). Registrar los resultados en una tabla.
- Probar cada pantalla del frontend: crear, editar, eliminar, mensajes de error.

### Capturas (`docs/capturas/`)
Eureka con los 5 servicios registrados, `docker compose ps` en *healthy*, respuestas de la API (Postman),
cada pantalla del frontend, el circuit breaker actuando (inventario detenido) y la base de datos con las
contraseñas cifradas.

### Documento final (`docs/documento-final/`)
PDF con las **7 secciones que pide el enunciado**, incluyendo el diagrama de arquitectura del README,
el modelo de datos de cada servicio, la tabla de endpoints, las pruebas realizadas y las capturas.
Dejar la propuesta inicial en `docs/propuesta/`.

---

## Checklist final antes de entregar

- [ ] `docker compose down -v && docker compose up --build -d` levanta todo sin errores
- [ ] Los 5 servicios aparecen en Eureka (http://localhost:8761)
- [ ] Todas las rutas responden a través del gateway (8090)
- [ ] CRUD completo de usuarios, medicamentos, mascotas, veterinarios, citas e historia clínica
- [ ] Login con contraseña BCrypt
- [ ] Historia clínica descuenta stock vía OpenFeign y el circuit breaker responde con fallback
- [ ] Frontend sin páginas "En construcción"
- [ ] README actualizado (estado de servicios y credenciales de prueba)
- [ ] Documento PDF y capturas en `docs/`
