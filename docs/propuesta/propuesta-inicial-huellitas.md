# Propuesta inicial del proyecto

## Sistema web de gestión para la clínica veterinaria Huellitas

- **Institución:** Universidad del Valle, sede Tuluá
- **Asignatura:** Desarrollo de Software III
- **Docente:** Mg(c). Juan Pablo Pinillos Reina
- **Fecha:** 14 de diciembre de 2026

| Integrante | Código |
|---|---:|
| Kevin Steven Posso Sánchez | 2380636 |
| Andrés Felipe Velásquez Moreno | 2459534 |
| Juan Manuel Molina | 2459373 |
| Alexander Zamora Sánchez | 2559731 |

> Esta propuesta se elaboró a partir del alcance funcional y la arquitectura documentados en el repositorio. No presenta entrevistas ni datos de campo como si se hubieran realizado.

## 1. Resumen

Se propone diseñar e implementar Huellitas, una aplicación web académica para apoyar la gestión de una clínica veterinaria. El sistema centraliza la información de mascotas, propietarios, veterinarios, citas, historias clínicas, medicamentos y usuarios. La solución organiza las responsabilidades en servicios independientes, ofrece una interfaz web y expone las operaciones mediante una API.

La arquitectura propuesta emplea Java 17, Spring Boot y Spring Cloud, PostgreSQL y Docker Compose. Eureka permite el registro y descubrimiento de servicios; el API Gateway ofrece un punto de entrada para las solicitudes; OpenFeign y Resilience4j soportan la comunicación y el manejo de fallos entre clínica e inventario.

## 2. Planteamiento del problema

La atención de una clínica veterinaria requiere consultar y mantener relacionados datos de pacientes, responsables, profesionales, agenda, antecedentes clínicos y medicamentos. Cuando esa información se administra en registros separados, coordinar la atención puede requerir búsquedas manuales y dificultar la continuidad entre una cita, la historia clínica y los productos utilizados en un tratamiento.

El proyecto aborda esta necesidad mediante una plataforma que reúna esas tareas en una aplicación web. También plantea separar los dominios funcionales para que la información de usuarios, clínica e inventario tenga responsabilidades y persistencia diferenciadas, manteniendo una forma uniforme de acceder a sus operaciones.

## 3. Justificación

Una herramienta web integrada puede facilitar la consulta de información operativa y clínica desde una interfaz común. Vincular las historias clínicas con el inventario permite registrar medicamentos asociados a tratamientos y controlar el descuento de existencias. La gestión de usuarios y roles ayuda a identificar a quienes acceden a la aplicación.

El proyecto también permite aplicar conceptos de desarrollo de software distribuido: diseño de API, persistencia relacional, separación por dominios, descubrimiento de servicios, enrutamiento centralizado, validación de datos, contenedorización y pruebas de integración.

## 4. Objetivos

### Objetivo general

Diseñar e implementar un sistema web modular para gestionar información clínica y operativa de una veterinaria, integrando servicios independientes y una interfaz accesible desde un navegador.

### Objetivos específicos

- Gestionar los registros de mascotas, veterinarios, citas e historias clínicas.
- Administrar medicamentos y existencias, asociando el consumo de inventario con las historias clínicas.
- Separar las funciones de clínica, inventario y usuarios, con bases de datos independientes.
- Proporcionar una interfaz web para las operaciones principales y un inicio de sesión con contraseñas almacenadas mediante BCrypt.
- Facilitar la comunicación entre servicios mediante Eureka, API Gateway y OpenFeign, con manejo de indisponibilidad mediante Resilience4j.
- Empaquetar el sistema con Docker Compose y verificar sus flujos mediante pruebas de API y de interfaz.

## 5. Alcance

### Funcionalidades incluidas

- Crear, consultar, actualizar y eliminar mascotas y veterinarios, respetando las relaciones existentes con citas e historias.
- Administrar citas y consultar historias clínicas asociadas a mascotas.
- Registrar medicamentos y controlar su stock.
- Descontar existencias cuando una historia clínica registra un medicamento; informar los casos de stock insuficiente o de indisponibilidad del servicio de inventario.
- Administrar usuarios con los roles ADMIN, RECEPCIONISTA y VETERINARIO, y ofrecer inicio y cierre de sesión en la aplicación web.
- Acceder a las API de los servicios de negocio mediante el API Gateway.
- Ejecutar la solución localmente mediante contenedores Docker.

### Fuera del alcance académico

- Integraciones con sistemas externos de facturación, pagos, correo, laboratorios o farmacias.
- Despliegue productivo en la nube y operación con datos clínicos reales.
- Autenticación distribuida mediante tokens para proteger directamente todas las API; el alcance implementado utiliza sesión web y BCrypt para las contraseñas.

## 6. Requisitos principales

### Requisitos funcionales

| Código | Requisito |
|---|---|
| RF-01 | El sistema permite gestionar mascotas y consultar sus datos de propietario. |
| RF-02 | El sistema permite gestionar veterinarios y sus especialidades. |
| RF-03 | El sistema permite registrar y administrar citas asociadas a mascotas y veterinarios. |
| RF-04 | El sistema permite registrar historias clínicas para una mascota. |
| RF-05 | El sistema permite gestionar medicamentos y consultar sus existencias. |
| RF-06 | Al asociar un medicamento a una historia clínica, el sistema solicita el descuento de stock y controla errores de negocio o indisponibilidad. |
| RF-07 | El sistema permite iniciar sesión con usuarios activos y asigna permisos de interfaz según el rol. |
| RF-08 | El sistema expone operaciones de usuarios, clínica e inventario mediante API REST accesibles a través del Gateway. |

### Requisitos no funcionales

- Mantener separados los datos de clínica, inventario y usuarios en bases de datos PostgreSQL.
- Validar las entradas y responder con códigos HTTP adecuados ante solicitudes inválidas, recursos inexistentes o conflictos.
- Almacenar contraseñas con BCrypt y no incluirlas en las respuestas de consulta de usuarios.
- Permitir el descubrimiento de servicios y el enrutamiento por nombre de servicio.
- Facilitar la instalación y ejecución local reproducible con Docker Compose y verificaciones de salud.

## 7. Solución técnica propuesta

La aplicación web se comunica con el API Gateway, que dirige las solicitudes hacia los servicios registrados en Eureka. Los microservicios de negocio mantienen persistencia independiente. Cuando una historia clínica requiere un medicamento, el servicio de clínica se comunica con inventario mediante OpenFeign; Resilience4j permite responder de manera controlada si inventario no está disponible.

| Componente | Tecnología | Puerto local |
|---|---|---:|
| Interfaz web | Spring Boot, Thymeleaf | 8080 |
| API Gateway | Spring Cloud Gateway | 8090 |
| Servicio de usuarios | Spring Boot, Spring Data JPA, BCrypt | 8081 |
| Servicio de clínica | Spring Boot, Spring Data JPA, OpenFeign, Resilience4j | 8082 |
| Servicio de inventario | Spring Boot, Spring Data JPA | 8083 |
| Registro y descubrimiento | Netflix Eureka | 8761 |
| Persistencia | PostgreSQL 16; bases `db_usuarios`, `db_clinica` y `db_inventario` | 5433 |
| Ejecución local | Docker Compose | — |

## 8. Plan de trabajo

1. Identificar los procesos y datos principales de la clínica veterinaria.
2. Definir los dominios de usuarios, clínica e inventario, sus entidades y contratos de API.
3. Implementar los servicios, las bases de datos y los datos de ejemplo.
4. Construir la interfaz web y conectarla con el Gateway.
5. Integrar el registro de servicios y la comunicación entre clínica e inventario, incluyendo manejo de errores.
6. Contenerizar la solución y validar los flujos funcionales, casos de error y recuperación ante indisponibilidad.
7. Documentar la arquitectura, pruebas y evidencias del sistema.

## 9. Resultados esperados

- Aplicación web con módulos para usuarios, mascotas, veterinarios, citas, historias clínicas e inventario.
- API REST enrutada por un Gateway y servicios registrados en Eureka.
- Bases de datos separadas por dominio y datos de ejemplo reproducibles.
- Integración de historias clínicas con el stock de medicamentos y respuesta controlada ante fallos.
- Proyecto ejecutable localmente con Docker Compose, acompañado de pruebas, documentación y capturas de evidencia.

## 10. Criterios de aceptación

- Los siete contenedores se inician correctamente y los cinco servicios de aplicación aparecen registrados en Eureka.
- Las funciones principales responden desde la interfaz web y las API se pueden invocar a través del Gateway.
- Las contraseñas de usuarios se almacenan cifradas con BCrypt y no se exponen en las respuestas de consulta.
- El registro de una historia con medicamento descuenta stock; el sistema maneja el stock insuficiente y la indisponibilidad de inventario sin guardar una historia incompleta.
- La documentación del repositorio describe la arquitectura, las pruebas y las evidencias del sistema.
