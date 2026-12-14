# PolicySuite

PolicySuite is a Java/Spring Boot insurance platform portfolio project (work in progress). It models policy and claims domain concepts with a focus on correctness, testability, and incremental backend architecture.

## Status

**Work in progress.**  
Current scope: project foundation, shared domain primitives, and an initial policy API slice. More features are planned and will be added incrementally.

## What’s implemented

- **Multi-module Maven monorepo** (Java 21, Spring Boot 4, Maven wrapper)
  - `platform/platform-common` — shared library
  - `services/policy-service` — runnable Spring Boot service
- **Shared domain primitives** (with unit tests)
  - `Money` value object using `BigDecimal` (explicit scale/currency, currency-mismatch protection)
  - Typed IDs (`PolicyId`, `ClaimId`)
  - Domain exceptions (`DomainException`, `NotFoundException`, `ConflictException`)
- **Policy domain model** (with unit tests)
  - `PolicyStatus` state machine (explicit allowed transitions)
  - `PolicyHolder` and `Coverage` value objects (validation/invariants)
  - `Policy` aggregate (`createDraft`, effective-period/currency/coverage invariants, controlled status transitions)
  - `ClaimStatus` and `Claim` domain seed (lifecycle transitions, positive-amount rule)
- **Initial policy API slice** (in-memory storage, TDD)
  - `POST /api/policies` — create a draft policy
  - `GET /api/policies/{id}` — fetch a policy by ID
  - Bean Validation for request input
  - RFC 9457-style `ProblemDetail` error responses (validation/not found)
  - Actuator health endpoint

## Tech stack

- Java 21
- Spring Boot 4.2.0
- Maven (wrapper included)
- JUnit 5, AssertJ, Spring Boot test support
- Jakarta Bean Validation

## Project structure

```text
policysuite/
  pom.xml
  platform/
    platform-common/      # shared money/IDs/errors
  services/
    policy-service/       # policy API + domain model
```

## Getting started

### Prerequisites

- Java 21+
- No local Maven install required (use `./mvnw`)

### Build and test

```bash
./mvnw -B verify
```

### Run the policy service

From the repository root (build dependency first, then run from the service module):

```bash
./mvnw -B -pl platform/platform-common install -DskipTests
cd services/policy-service
../../mvnw -B spring-boot:run
```

The service starts on `http://localhost:8080`.

### Health check

```bash
curl -s http://localhost:8080/actuator/health
```

## Example API usage

### Create a policy

```bash
curl -i -X POST http://localhost:8080/api/policies \
  -H 'Content-Type: application/json' \
  -d '{
    "holderName": "Jane Doe",
    "holderEmail": "jane.doe@example.com",
    "coverages": [
      {
        "peril": "COLLISION",
        "limit": 10000.00,
        "deductible": 500.00
      }
    ],
    "premium": 120.00,
    "currency": "USD",
    "effectiveFrom": "2026-01-01",
    "effectiveTo": "2026-12-31"
  }'
```

### Get a policy

```bash
curl -s http://localhost:8080/api/policies/<policy-id>
```

### Validation error example

Invalid input returns a `400 Bad Request` with a `ProblemDetail` response (`application/problem+json`).

## Design notes (current)

- **Money safety:** monetary values use `BigDecimal` (not `float`/`double`) and require explicit currency.
- **Domain invariants:** invalid policy/coverage/claim states are rejected early (e.g., invalid date range, invalid status transition, currency mismatch).
- **API boundary:** DTOs + validation at the edge; domain rules enforced in domain/service code.
- **Incremental delivery:** this repository is being built in small, tested slices.

## Planned next

- PostgreSQL persistence with Flyway migrations and JPA
- Integration tests with Testcontainers
- Claims service/workflow endpoints
- Premium/rating service
- Event-driven messaging (outbox + Kafka)
- Concurrency/idempotency hardening and rate limiting

## License

Licensed under the Apache License 2.0. See [LICENSE](LICENSE).
