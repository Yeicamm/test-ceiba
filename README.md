# VidaCruz - Triaje digital y asistente clinico

Sistema backend reactivo para clasificar pacientes de urgencias y consultar protocolos clinicos con RAG.

Este README documenta como levantar el sistema y como barrer en Postman cada servicio REST pedido en el enunciado.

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

El triaje no depende del asistente. El asistente reconstruye el estado de urgencias consumiendo Kafka; no llama la API de triaje.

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

Requisitos: Docker Desktop abierto, con el motor de Docker en ejecucion, y un archivo `.env` basado en `.env.example`.

El **engine** (motor) es el servicio de Docker que corre en segundo plano y permite crear contenedores. En Docker Desktop aparece como **Engine running** cuando ya esta listo. Si Docker Desktop esta cerrado o el motor no arranco, `docker compose up --build` no puede levantar Postgres, Redis, Kafka ni los dos servicios.

```bash
docker compose up --build
```

Servicios:

| Servicio | URL |
|---|---|
| Triage | `http://localhost:8081` |
| Asistente | `http://localhost:8082` |
| PostgreSQL | `localhost:5432` |
| Redis | `localhost:6379` |
| Kafka | `localhost:9092` |

Header obligatorio en las APIs de negocio: `X-API-Key`.

- Triage: `local-triage-key`
- Asistente: `local-asistente-key`

Header opcional de correlacion: `X-Correlation-Id`.

En Docker Compose el SLA de `CRITICO` queda en 1 minuto y el scheduler corre cada 10 segundos, para poder probar el escalamiento sin esperar 5 minutos. Los valores de RN-02 en `application.yml` siguen siendo 5 / 10 / 30 / 60 / 120.

## Postman

Importa estos dos archivos:

1. Collection: [`docs/postman/VidaCruz.postman_collection.json`](docs/postman/VidaCruz.postman_collection.json)
2. Environment: [`docs/postman/VidaCruz.postman_environment.json`](docs/postman/VidaCruz.postman_environment.json)

En Postman:

1. **Import** → selecciona ambos JSON
2. Arriba a la derecha elige el environment **VidaCruz local**
3. Ejecuta las carpetas en orden `00` a `08`
4. Los POST de E1-E6 guardan solos el `id` en `e1Id` ... `e6Id`

Variables del environment:

| Variable | Valor local |
|---|---|
| `triageUrl` | `http://localhost:8081` |
| `asistenteUrl` | `http://localhost:8082` |
| `triageApiKey` | `local-triage-key` |
| `asistenteApiKey` | `local-asistente-key` |
| `e1Id` ... `e6Id` | se llenan al registrar |

Headers comunes de triaje:

```http
Content-Type: application/json
X-API-Key: local-triage-key
```

Headers comunes de asistente:

```http
Content-Type: application/json
X-API-Key: local-asistente-key
```

## Catalogo de servicios REST

### Triage (`http://localhost:8081`)

| Metodo | URL | Requerimiento | Auth |
|---|---|---|---|
| POST | `/triage/pacientes` | RF-01 registro y clasificacion | API key |
| GET | `/triage/pacientes/{id}` | RF-02 consulta de paciente | API key |
| PATCH | `/triage/pacientes/{id}/estado` | RF-02 flujo de estados | API key |
| GET | `/triage/reportes/operacion?desde=&hasta=` | RF-05 reporte | API key |
| GET | `/actuator/health` | Observabilidad | No |
| GET | `/actuator/health/liveness` | Probe | No |
| GET | `/actuator/health/readiness` | Probe | No |
| GET | `/actuator/prometheus` | Metricas | No |

### Asistente (`http://localhost:8082`)

| Metodo | URL | Requerimiento | Auth |
|---|---|---|---|
| POST | `/asistente/consulta` | RF-04A RAG | API key |
| GET | `/asistente/estado-urgencias` | RF-04B vista en tiempo real | API key |
| GET | `/actuator/health` | Observabilidad | No |
| GET | `/actuator/health/liveness` | Probe | No |
| GET | `/actuator/health/readiness` | Probe | No |
| GET | `/actuator/prometheus` | Metricas | No |

## Barrido REST en Postman

Sustituye `{id}` por el UUID que devuelva el POST. En la collection eso queda en `{{e1Id}}`, `{{e2Id}}`, etc.

### 0. Salud

```http
GET http://localhost:8081/actuator/health
GET http://localhost:8081/actuator/health/liveness
GET http://localhost:8081/actuator/health/readiness
GET http://localhost:8082/actuator/health
GET http://localhost:8082/actuator/health/liveness
GET http://localhost:8082/actuator/health/readiness
```

Esperado: `200` y `"status": "UP"`. Sin API key.

### 1. Seguridad

```http
POST http://localhost:8081/triage/pacientes
Content-Type: application/json
```

Body: el mismo de E1, **sin** `X-API-Key`.

Esperado: `401`.

```http
GET http://localhost:8082/asistente/estado-urgencias
```

Esperado: `401`.

### 2. RF-01 Registro y clasificacion

```http
POST http://localhost:8081/triage/pacientes
Content-Type: application/json
X-API-Key: local-triage-key
X-Correlation-Id: postman-e1
```

E1 CRITICO:

```json
{
  "nombreCompleto": "Ana Perez",
  "edad": 40,
  "frecuenciaCardiaca": 130,
  "presionSistolica": 180,
  "presionDiastolica": 110,
  "spo2": 97,
  "temperatura": 36.8,
  "dolor": 8,
  "gcs": 15,
  "quejaPrincipal": "Dolor toracico"
}
```

Esperado: `201`, `nivel=CRITICO`, `estado=REGISTRADO`, `fechaRegistro` ISO-8601. En Compose, `slaMinutos=1`. Guarda el `id`.

E2 URGENTE:

```json
{
  "nombreCompleto": "Luis Gomez",
  "edad": 55,
  "frecuenciaCardiaca": 95,
  "presionSistolica": 150,
  "presionDiastolica": 95,
  "spo2": 91,
  "temperatura": 37.0,
  "dolor": 4,
  "gcs": 15,
  "quejaPrincipal": "Dificultad para respirar"
}
```

E3 URGENTE_2:

```json
{
  "nombreCompleto": "Marta Ruiz",
  "edad": 33,
  "frecuenciaCardiaca": 88,
  "presionSistolica": 130,
  "presionDiastolica": 85,
  "spo2": 98,
  "temperatura": 38.2,
  "dolor": 6,
  "gcs": 15,
  "quejaPrincipal": "Fiebre"
}
```

E4 NO_URGENTE:

```json
{
  "nombreCompleto": "Jorge Diaz",
  "edad": 28,
  "frecuenciaCardiaca": 72,
  "presionSistolica": 120,
  "presionDiastolica": 80,
  "spo2": 99,
  "temperatura": 36.5,
  "dolor": 2,
  "gcs": 15,
  "quejaPrincipal": "Herida por cortar"
}
```

E5 NO_URGENTE_2:

```json
{
  "nombreCompleto": "Sofia Leon",
  "edad": 61,
  "frecuenciaCardiaca": 70,
  "presionSistolica": 115,
  "presionDiastolica": 75,
  "spo2": 99,
  "temperatura": 36.4,
  "dolor": 0,
  "gcs": 15,
  "quejaPrincipal": "Renovacion de recetario"
}
```

E6 CRITICO:

```json
{
  "nombreCompleto": "Pedro Nino",
  "edad": 70,
  "frecuenciaCardiaca": 35,
  "presionSistolica": 80,
  "presionDiastolica": 50,
  "spo2": 85,
  "temperatura": 35.9,
  "dolor": 0,
  "gcs": 6,
  "quejaPrincipal": "Inconsciente"
}
```

| Caso | Nivel | SLA aplicacion | SLA Compose |
|---|---|---|---|
| E1 | CRITICO | 5 | 1 |
| E2 | URGENTE | 10 | 10 |
| E3 | URGENTE_2 | 30 | 30 |
| E4 | NO_URGENTE | 60 | 60 |
| E5 | NO_URGENTE_2 | 120 | 120 |
| E6 | CRITICO | 5 | 1 |

### 3. Validaciones RF-01

Mismo `POST /triage/pacientes` con API key.

FC fuera de rango (`frecuenciaCardiaca`: 10) → `400` y `"campo": "frecuenciaCardiaca"`.

Diastolica mayor o igual que sistolica (`presionSistolica`: 110, `presionDiastolica`: 120) → `400` y `"campo": "presionDiastolica"`.

Rangos validos: FC 20-250, sistolica 60-260, diastolica 30-160 y menor que sistolica, SpO2 70-100, temperatura 34.0-42.0, dolor 0-10, GCS 3-15, edad 0-120, nombre 3-100 caracteres.

### 4. RF-02 Consulta y estados

```http
GET http://localhost:8081/triage/pacientes/{id-e2}
X-API-Key: local-triage-key
```

Esperado: `200` con datos completos, `estado`, `escalado` y `minutosEnEstadoActual`.

```http
PATCH http://localhost:8081/triage/pacientes/{id-e2}/estado
Content-Type: application/json
X-API-Key: local-triage-key

{
  "estado": "EN_CONSULTA"
}
```

```http
PATCH http://localhost:8081/triage/pacientes/{id-e2}/estado
Content-Type: application/json
X-API-Key: local-triage-key

{
  "estado": "ALTA"
}
```

Alta directa de E4:

```http
PATCH http://localhost:8081/triage/pacientes/{id-e4}/estado
Content-Type: application/json
X-API-Key: local-triage-key

{
  "estado": "ALTA"
}
```

Transicion invalida sobre E2 ya en ALTA:

```http
PATCH http://localhost:8081/triage/pacientes/{id-e2}/estado
Content-Type: application/json
X-API-Key: local-triage-key

{
  "estado": "EN_CONSULTA"
}
```

Esperado: `409` y `Transicion invalida de ALTA a EN_CONSULTA`.

Transiciones validas: `REGISTRADO -> EN_CONSULTA`, `REGISTRADO -> ALTA`, `EN_CONSULTA -> ALTA`.

### 5. RF-03 SLA

1. Deja E1 en `REGISTRADO` (no lo pases a consulta).
2. Espera un poco mas de 1 minuto.
3. Vuelve a consultar:

```http
GET http://localhost:8081/triage/pacientes/{id-e1}
X-API-Key: local-triage-key
```

Esperado: `escalado=true` y `estado=REGISTRADO`.

4. Consulta otra vez 15 segundos despues. El flag sigue en `true` (RN-03).

Un paciente en `EN_CONSULTA` o `ALTA` no se escala.

### 6. RF-04A RAG

```http
POST http://localhost:8082/asistente/consulta
Content-Type: application/json
X-API-Key: local-asistente-key
```

```json
{ "pregunta": "Cuales son las medidas iniciales ante una crisis hipertensiva?" }
```

Esperado: contenido de PROTO-001 y cita en `fuentes`.

```json
{ "pregunta": "Cuando se administra el primer antibiotico en sepsis?" }
```

Esperado: contenido de PROTO-002 y cita en `fuentes`.

```json
{ "pregunta": "Cual es el tratamiento de primera linea para la diabetes tipo 2?" }
```

Esperado:

```json
{
  "respuesta": "No existe protocolo disponible para esta pregunta.",
  "fuentes": []
}
```

Si `OPENAI_API_KEY` no tiene creditos, el asistente responde con el fragmento recuperado del corpus y su cita.

### 7. RF-04B Estado de urgencias

Espera 2-4 segundos despues de registrar o dar de alta.

```http
GET http://localhost:8082/asistente/estado-urgencias
X-API-Key: local-asistente-key
```

Esperado: `200` con `activosPorNivel` y `totalActivos`. Cuenta pacientes que no estan en `ALTA`.

### 8. RF-05 Reporte

```http
GET http://localhost:8081/triage/reportes/operacion?desde=2026-12-22T00:00:00Z&hasta=2026-12-24T00:00:00Z
X-API-Key: local-triage-key
```

Esperado: `200` con lista por hora: `totalRegistrados`, conteos por nivel, `tiempoPromedioEsperaMinutos` y `p95EsperaMinutos`. Ajusta `desde` y `hasta` al rango de tu prueba.

### 9. RF-06 Alertas

RF-06 no es un endpoint REST. Despues del escalamiento de E1, revisa el log del contenedor: debe aparecer `ALERTA_CLINICA paciente escalado`. El mismo hecho viaja en Kafka como `paciente_escalado`. Decision en ADR-003.

### 10. Kafka

Tampoco es REST. Tras el barrido de Postman deben existir en `triaje.eventos` los tipos `paciente_registrado`, `paciente_en_consulta`, `paciente_alta` y `paciente_escalado`. Formato en ADR-004.

### 11. Metricas

```http
GET http://localhost:8081/actuator/prometheus
GET http://localhost:8082/actuator/prometheus
```

Busca `triage_clasificaciones_total`, `triage_escalamientos_total` y `asistente_llm_latencia_seconds`.

## Checklist del barrido

| Punto | Request Postman | Resultado esperado |
|---|---|---|
| Salud | GET `/actuator/health` 8081 y 8082 | 200 UP |
| Auth | POST sin `X-API-Key` | 401 |
| RF-01 / RN-01 | POST E1-E6 | niveles y SLA correctos |
| Validaciones | FC=10 y diastolica >= sistolica | 400 con campo |
| RF-02 GET | GET `/triage/pacientes/{id}` | datos, estado, escalado, tiempo |
| RF-02 flujo | PATCH EN_CONSULTA y ALTA | 200 |
| RF-02 alta directa | PATCH E4 a ALTA | 200 |
| RF-02 invalida | PATCH ALTA a EN_CONSULTA | 409 |
| RF-03 / RN-02 | GET E1 despues de > 1 min | `escalado=true` |
| RN-03 | segundo GET de E1 | un solo escalamiento |
| RF-04A | 3 POST `/asistente/consulta` | citas PROTO-001/002 y caso sin protocolo |
| RF-04B | GET `/asistente/estado-urgencias` | conteos por nivel |
| RF-05 | GET `/triage/reportes/operacion` | hora, niveles, promedio, p95 |
| RF-06 | log `ALERTA_CLINICA` | alerta al escalar |
| Kafka | topic `triaje.eventos` | 4 tipos de evento |
| Metricas | GET `/actuator/prometheus` | clasificaciones, escalamientos, latencia LLM |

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
