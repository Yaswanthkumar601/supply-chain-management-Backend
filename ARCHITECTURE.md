# SCM App — Architecture Overview

## Purpose

This document provides a concise architecture overview of the `scm-app` project so a manager can understand the problem being solved, the implemented solution, the technology stack, how the system works, and key recommendations for production readiness.

---

**Project at a glance**

- Name: scm-app
- Primary language: Java
- Framework: Spring Boot (3.x)
- Build: Maven
- Main entry: `ScmAppApplication` ([src/main/java/com/supplychain/scmapp/ScmAppApplication.java](src/main/java/com/supplychain/scmapp/ScmAppApplication.java))
- Documentation: [HELP.md](HELP.md)

---

## Problem Statement

Large organizations with distributed suppliers, warehouses, fleets, procurement and inventory processes need a centralized system to manage and coordinate supply chain activities — orders, procurement, inventory, logistics, supplier management, reporting and authentication — to reduce stockouts, improve fulfillment lead times, and provide operational visibility.

## Solution Summary

`scm-app` is a modular Spring Boot application that provides REST APIs and server-side logic for supply chain operations. It implements common layered architecture (controllers -> services -> repositories) and uses PostgreSQL for persistent storage, Redis for caching, and JWT-based security for API access.

---

## Tech Stack

- Language: Java 21
- Frameworks: Spring Boot (parent in [pom.xml](pom.xml)), Spring Web, Spring Data JPA, Spring Security, Spring Data Redis
- Persistence: PostgreSQL (runtime dependency in `pom.xml`), JPA / Hibernate
- Cache: Redis
- Authentication: JWT (io.jsonwebtoken jjwt libraries)
- Build: Maven (`pom.xml`) with Spring Boot Maven Plugin
- Dev: Spring Boot DevTools, Lombok (compile-time)

Configuration location: [src/main/resources/application.properties](src/main/resources/application.properties)

---

## High-level Architecture (logical)

Client (web/mobile/other services)
-> HTTP REST
-> Load Balancer / Ingress
-> `scm-app` (Spring Boot) - Controllers (REST endpoints) - Services (business logic) - Repositories (Spring Data JPA to PostgreSQL) - Redis (cache, session or messaging) - Security (Spring Security + JWT)

Storage:

- Primary: PostgreSQL (persistent transactional data)
- Cache: Redis (fast lookup, possible session or cache)

---

## Major Modules (packages)

- `auth` — authentication & JWT handling, security configuration
- `fleet` — fleet management APIs/services
- `inventory` — inventory models, services, controllers
- `logistics` — logistics operations
- `order` — order lifecycle management
- `procurement` — procurement processes
- `reports` — reporting endpoints/services
- `supplier` — supplier management
- `warehouse` — warehouse management
- `common`, `config` — shared utilities, app configuration

Each module follows a typical `controller` / `service` / `repository` pattern allowing separation of concerns.

---

## How it Works (request flow)

1. Client sends HTTP request (JSON) to REST endpoint.
2. Request reaches Controller which validates input and performs authentication/authorization (JWT + Spring Security).
3. Controller delegates to Service layer for business processing.
4. Service uses Repository (Spring Data JPA) to read/write PostgreSQL, and may consult Redis for cached data.
5. Service returns results to Controller which maps to response DTOs and returns HTTP response.

Cross-cutting concerns: Validation, Logging, Exception Handling, Security.

---

## Key configuration / runtime details

- Default port: 8080 (see [application.properties](src/main/resources/application.properties))
- Datasource: PostgreSQL connection configured in application properties
  - `spring.datasource.url=jdbc:postgresql://localhost:5432/supply_chain_db`
- Redis: `spring.data.redis.host` and `port` set in properties
- JWT secret: `app.jwt.secret` defined in properties (must be externalized in production)

Run locally (example):

```bash
./mvnw spring-boot:run
```

or

```bash
mvn spring-boot:run
```

---

## Important files to inspect

- Project build and dependencies: [pom.xml](pom.xml)
- App entrypoint: [src/main/java/com/supplychain/scmapp/ScmAppApplication.java](src/main/java/com/supplychain/scmapp/ScmAppApplication.java)
- App configuration: [src/main/resources/application.properties](src/main/resources/application.properties)
- Developer notes: [HELP.md](HELP.md)

---

## Security & Secrets

- JWT is used for auth. The `app.jwt.secret` in `application.properties` must not be committed for production; use environment variables or a secret manager.
- Database credentials in `application.properties` are for local/dev; use externalized secrets in production.

## Observability & Production Readiness (recommendations)

- Add health checks (`/actuator/health`) and metrics (`/actuator/metrics`).
- Add structured logging and correlation IDs.
- Add request/response auditing for critical operations.
- Add DB migrations (Flyway or Liquibase) instead of relying on `hibernate.ddl-auto=update` for production.
- Configure connection pooling and tune JPA/DB settings.
- Configure Redis with authentication and use it for caching layers with TTLs.
- Centralize secrets (Vault, AWS Secrets Manager, Azure Key Vault).
- Add CI pipeline steps: build, unit tests, integration tests, container image build, vulnerability scans.

---

## Scaling and Deployment Suggestions

- Containerize with Docker and deploy using Kubernetes or a cloud-managed service.
- Use horizontal scaling behind a load balancer; keep the application stateless (store sessions in Redis if needed).
- Use a managed PostgreSQL and Redis for production for reliability and backups.

---

## Risks & Next Steps

- Sensitive information stored in properties — must be externalized.
- No DB migration tool detected — add Flyway/Liquibase.
- Add end-to-end and integration tests for critical flows (order/procurement/inventory).

Next steps I can do for you (pick any):

- Add `ARCHITECTURE.md` improvements with diagrams or sequence flows.
- Create a `Dockerfile` and Kubernetes manifest for deployment.
- Add a basic `actuator` and `Flyway` integration and commit changes.

---

Document generated from project files: [pom.xml](pom.xml), [src/main/java/com/supplychain/scmapp/ScmAppApplication.java](src/main/java/com/supplychain/scmapp/ScmAppApplication.java), [src/main/resources/application.properties](src/main/resources/application.properties), [HELP.md](HELP.md).
