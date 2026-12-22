# VidaCruz - Triaje digital y asistente clinico

Sistema backend reactivo para clasificar pacientes de urgencias y consultar protocolos clinicos con RAG.

## Arquitectura

```text
                 +------------------+
  Cliente API -->| triage-service   |-- R2DBC --> PostgreSQL
                 | WebFlux + SLA    |-- eventos -> Kafka triaje.eventos
                 +------------------+
                                              |
                                              v
                 +------------------+     Redis vista urgencias
  Cliente API -->| asistente-service|
                 | RAG + breaker    |-- OpenAI
                 +------------------+
```

Cada servicio usa arquitectura hexagonal:
- `domain`: reglas y puertos
- `application`: casos de uso
- `infrastructure`: WebFlux, R2DBC, Kafka, Redis, Spring AI

El triaje no depende del asistente. Si el LLM falla, el asistente responde con el fragmento recuperado del corpus y sus citas. El triaje sigue operando.

## Tecnologias

- Java 21, Spring Boot 3.4, WebFlux, Project Reactor
- R2DBC + PostgreSQL
- Kafka (`triaje.eventos`, JSON)
- Redis
- Spring AI + OpenAI
- Resilience4j
- Micrometer / Actuator
- Docker Compose y manifests AKS

## Ejecucion local

Requisitos: Docker Desktop con el engine activo y un archivo `.env` basado en `.env.example`.

```bash
docker compose up --build
```

Servicios:
- Triage: `http://localhost:8081`
- Asistente: `http://localhost:8082`

Header obligatorio: `X-API-Key`. Valores por defecto locales:
- Triage: `local-triage-key`
- Asistente: `local-asistente-key`

## Ejemplos

```bash
curl -X POST http://localhost:8081/triage/pacientes \
  -H "Content-Type: application/json" \
  -H "X-API-Key: local-triage-key" \
  -d "{\"nombreCompleto\":\"Ana Perez\",\"edad\":40,\"frecuenciaCardiaca\":130,\"presionSistolica\":180,\"presionDiastolica\":110,\"spo2\":97,\"temperatura\":36.8,\"dolor\":8,\"gcs\":15,\"quejaPrincipal\":\"Dolor toracico\"}"
```

```bash
curl -X POST http://localhost:8082/asistente/consulta \
  -H "Content-Type: application/json" \
  -H "X-API-Key: local-asistente-key" \
  -d "{\"pregunta\":\"Cuales son las medidas iniciales ante una crisis hipertensiva?\"}"
```

## Tests

```bash
mvn test
```

Cubren clasificacion E1-E6, transiciones de estado, idempotencia de escalamiento, citas RAG y el caso sin protocolo.

## Kubernetes / Azure

Manifests en `k8s/` para AKS: Deployment, Service, liveness y readiness. Imagenes previstas en Azure Container Registry. Region objetivo: East US.

## Decisiones

- [ADR-001](docs/adr/ADR-001-descomposicion-servicios.md)
- [ADR-002](docs/adr/ADR-002-vector-store-y-rag.md)
- [ADR-003](docs/adr/ADR-003-alertas-escalamiento.md)
- [ADR-004](docs/adr/ADR-004-formato-eventos.md)

## Seguridad

Las API keys y `OPENAI_API_KEY` se leen de variables de entorno. No hay credenciales en el repositorio.
