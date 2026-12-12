# Architecture Diagram

Huellitas is a Docker Compose application composed of a Thymeleaf web interface, a Spring Cloud Gateway, service discovery, and independently persisted business services. The diagrams describe the implementation verified in this repository; the users service currently exposes only its health ping.

## Application Architecture

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
~~~mermaid
flowchart TD
    subgraph Client["Cliente"]
        Browser["Navegador web"]
    end
    subgraph Presentation["Presentacion"]
        Frontend["frontend-web Thymeleaf :8080"]
    end
    subgraph Discovery["Entrada y descubrimiento"]
        Gateway["API Gateway :8090"]
        Eureka["Eureka Server :8761"]
    end
    subgraph Services["Servicios de negocio"]
        Users["ms-usuarios :8081"]
        Clinic["ms-clinica :8082"]
        Inventory["ms-inventario :8083"]
    end
    subgraph Storage["Persistencia PostgreSQL"]
        UsersDb[("db_usuarios")]
        ClinicDb[("db_clinica")]
        InventoryDb[("db_inventario")]
    end

    Browser -->|"HTTP"| Frontend
    Frontend -->|"RestClient"| Gateway
    Gateway -.->|"descubrimiento"| Eureka
    Users -.->|"registro"| Eureka
    Clinic -.->|"registro"| Eureka
    Inventory -.->|"registro"| Eureka
    Gateway -->|"rutas lb"| Users
    Gateway -->|"rutas lb"| Clinic
    Gateway -->|"rutas lb"| Inventory
    Users -->|"JDBC configurado"| UsersDb
    Clinic -->|"JPA"| ClinicDb
    Inventory -->|"JPA"| InventoryDb
    Clinic -->|"OpenFeign y Circuit Breaker"| Inventory
~~~

### Technology Stack Summary

| Layer | Technology | Version | Purpose |
|---|---|---|---|
| Runtime | Java | 17 | Runtime for all Spring services |
| Application framework | Spring Boot | 3.5.15 | REST APIs, dependency injection and web application |
| Service discovery and routing | Spring Cloud Netflix Eureka and Gateway | 2025.0.3 | Registration, discovery and API routing |
| Inter-service communication | OpenFeign and Resilience4j | Managed by Spring Cloud | Inventory lookups, stock deduction and fallback |
| Web presentation | Thymeleaf | 3.1 | Server-rendered clinic screens |
| Persistence | PostgreSQL | 16 | Separate database per business service |
| Packaging | Docker Compose | v2 | Local orchestration of seven containers |

### Data Storage & External Services

PostgreSQL runs in one container and creates `db_usuarios`, `db_clinica` and `db_inventario`; the services use separate JDBC URLs. The clinic service calls inventory synchronously through OpenFeign and Eureka, while Resilience4j supplies a 503 fallback when inventory is unavailable. The users service is configured with a datasource, but this repository version does not yet include its user entity or API.

### Key Architectural Decisions

- The browser uses the server-rendered frontend, which sends API requests through the gateway rather than calling business services directly.
- Each business service owns its database; the clinical history stores the inventory medicine identifier without a cross-database foreign key.
- Eureka resolves service names, and the clinic-to-inventory call is protected by a Circuit Breaker.

## Component Relationships

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
~~~mermaid
flowchart LR
    subgraph cPresentation["Presentacion"]
        cPages["Controladores web Thymeleaf"]
        cRestControllers["Controladores REST"]
    end
    subgraph cBusiness["Logica de negocio"]
        cWebServices["Servicios web RestClient"]
        cClinicServices["Servicios de clinica"]
        cInventoryService["Servicio de inventario"]
        cUsersPing["Ping de usuarios"]
        cFeign["Cliente OpenFeign"]
    end
    subgraph cData["Acceso a datos"]
        cClinicRepos["Repositorios Spring Data JPA"]
        cInventoryRepo["Repositorio de medicamentos"]
        cClinicEntities["Entidades de clinica"]
        cInventoryEntity["Entidad medicamento"]
        cPostgres["PostgreSQL"]
    end
    subgraph cInfrastructure["Infraestructura transversal"]
        cGateway["API Gateway"]
        cEureka["Eureka"]
        cResilience["Resilience4j"]
        cValidation["Validacion y manejo de errores"]
    end

    cPages -->|"consume"| cWebServices
    cWebServices -->|"HTTP por gateway"| cGateway
    cGateway -->|"descubre servicios"| cEureka
    cGateway -->|"enruta REST"| cRestControllers
    cRestControllers -->|"delegan"| cClinicServices
    cRestControllers -->|"delegan"| cInventoryService
    cClinicServices -->|"consulta"| cClinicRepos
    cInventoryService -->|"consulta"| cInventoryRepo
    cClinicRepos -->|"mapea"| cClinicEntities
    cInventoryRepo -->|"mapea"| cInventoryEntity
    cClinicEntities -->|"persisten en"| cPostgres
    cInventoryEntity -->|"persiste en"| cPostgres
    cClinicServices -->|"invoca"| cFeign
    cFeign -->|"consulta y descuenta"| cInventoryService
    cResilience -.->|"protege"| cFeign
    cValidation -.->|"valida solicitudes"| cRestControllers
~~~

### Component Inventory

| Component | Layer | Type | Responsibility |
|---|---|---|---|
| Thymeleaf page controllers | Presentation | Spring MVC controllers | Render home, pets, veterinarians, appointments, clinical history and medicines |
| REST controllers | Presentation | Spring REST controllers | Expose clinical and inventory resources through HTTP |
| Web services | Business logic | Spring services using RestClient | Call the API gateway for frontend data |
| Clinical services | Business logic | Spring services | Apply clinical rules and coordinate repositories and inventory |
| Inventory service | Business logic | Spring service | Manage medicine data, validation and stock |
| OpenFeign client | Integration | Declarative HTTP client | Read medicine data and request stock deduction |
| Spring Data repositories | Data access | JPA repositories | Persist clinical and inventory entities |
| PostgreSQL | Infrastructure | Relational database | Store service-owned data in separate databases |
| Eureka and API Gateway | Infrastructure | Discovery and routing | Register services and route incoming API requests |
| Resilience4j | Cross-cutting | Circuit Breaker | Return a controlled 503 when inventory is unavailable |
| Validation and exception advice | Cross-cutting | Jakarta Validation and REST advice | Validate requests and map failures to HTTP responses |
