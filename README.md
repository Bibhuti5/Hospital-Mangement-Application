# Hospital Management Platform (Spring Boot Microservices)

This repository contains a modular Hospital Management Application built with Spring Boot. It demonstrates a healthcare data pipeline using FHIR R4 with REST and Kafka sources, a Kafka consumer that transforms and forwards to a FHIR server, a monitoring service that persists status to MongoDB and triggers notifications, and a dashboard reader service.

## Architecture

```mermaid
flowchart LR
  subgraph Sources
    A[App A\nREST Source] -->|FHIR R4 REST| FHIR[FHIR Server\n(HAPI JPA)]
    B[App B\nKafka Source] -->|JSON| K[(Kafka)]
  end

  K --> C[Kafka Consumer\nFHIR Transformer]
  C -->|FHIR R4 REST| FHIR

  FHIR <-->|Poll/Query\nR4| M[Monitoring Service]
  M -->|Status + Metadata| DB[(MongoDB)]
  M -->|Notify| N[Notification Service\nSMTP/SendGrid]

  DB --> R[App C\nMongoDB Reader]

  subgraph Observability
    P[Prometheus] --> G[Grafana]
  end

  A -->|/actuator/prometheus| P
  B -->|/actuator/prometheus| P
  C -->|/actuator/prometheus| P
  M -->|/actuator/prometheus| P
  N -->|/actuator/prometheus| P
  R -->|/actuator/prometheus| P
```

Services:
- App A (REST API Source): Accepts healthcare data and forwards to FHIR (R4) via REST/HAPI client.
- App B (Kafka Source): Publishes healthcare data to Kafka in JSON.
- Kafka Consumer Service: Consumes from Kafka, transforms to FHIR resources, pushes to FHIR server.
- FHIR Server: External HAPI FHIR JPA Server (containerized).
- Monitoring Service: Polls FHIR server, stores statuses in MongoDB, triggers Notification Service.
- Notification Service: Sends email alerts.
- App C (MongoDB Reader): Reads statuses from MongoDB for dashboards.

Cross-cutting:
- OAuth2 Resource Server (JWT), Micrometer + Prometheus, centralized JSON logging, Spring Retry.
- Environment-driven configuration.

## Quickstart

Requirements:
- Docker + Docker Compose
- Java 17, Maven 3.9+ (for local build)

Build all services:
```bash
mvn -q -DskipTests package
```

Run the stack:
```bash
docker compose -f docker/docker-compose.yml up --build
```

Generate a dev JWT (writes to `./scripts/token.jwt`):
```bash
python3 scripts/generate_jwt.py
```

Send sample REST data to App A:
```bash
scripts/send-rest-sample.sh
```

Publish sample Kafka message (App B not required):
```bash
scripts/produce-kafka-sample.sh
```

Query statuses via App C:
```bash
curl -H "Authorization: Bearer $(cat scripts/token.jwt)" http://localhost:8086/api/v1/reports
```

## Modules

- `common`: Shared DTOs, FHIR utilities, security and retry config.
- `app-a-rest-source`: REST ingestion service.
- `app-b-kafka-source`: Kafka publisher service.
- `kafka-consumer-service`: Kafka consumer and FHIR forwarder.
- `monitoring-service`: FHIR polling, MongoDB persistence, notification trigger.
- `notification-service`: Email sender.
- `app-c-mongo-reader`: Mongo-backed status APIs for dashboards.

## Observability

- Prometheus at `http://localhost:9090`
- Grafana at `http://localhost:3000` (admin/admin). Pre-provisioned Prometheus datasource. Import dashboards for JVM/Spring via Grafana UI.
- Each service exposes `/actuator/health` and `/actuator/prometheus`.

## Security

Each service is an OAuth2 Resource Server (JWT). For development, tokens are signed using the included RSA key pair in `secrets/`. Configure via environment variables:
- `JWT_PUBLIC_KEY` (PEM contents) or `JWT_JWK_SET_URI`
- `JWT_ISSUER`, `JWT_AUDIENCE`

To disable auth in local compose, set `DISABLE_AUTH=true` (already set in `docker-compose.yml`).

## Configuration

All configuration is environment-first. See each module's `application.yml` for defaults.

## Disclaimer

This is reference scaffolding for demonstration and is not production-hardened. Replace the dev RSA keys and configure a proper IdP (e.g., Keycloak, Auth0) for real deployments.