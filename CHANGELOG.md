# Changelog

All notable changes to this project will be documented in this file.

## [Unreleased]

### Added
- Monorepo root Maven aggregator (Java 21, Spring Boot 4.2.0, Maven wrapper) with `platform-common` and `policy-service` modules.
- `platform-common`: `Money` value object (BigDecimal, scale 2, currency validation) and shared IDs/exceptions (`PolicyId`, `ClaimId`, `DomainException`, `NotFoundException`, `ConflictException`) with unit tests.
- `policy-service`: Spring Boot skeleton with actuator health endpoint and first policy API slice (`POST /api/policies`, `GET /api/policies/{id}`) using in-memory storage, Bean Validation, and ProblemDetail error responses.
- Domain model for policy lifecycle: `PolicyStatus` transition table, `PolicyHolder`, `Coverage`, and `Policy` aggregate with holder/coverage/date/currency invariants.
- Claim domain seed: `ClaimStatus` transition table and `Claim` with positive-amount validation and controlled lifecycle transitions.
- Policy API slice adapted to the richer domain model (holder email, effective dates, coverages, initial `DRAFT` status).
- Persistence test foundation for `policy-service`: JPA/Flyway/Postgres/Testcontainers dependencies, `ddl-auto=validate`, and real Postgres containers wired into Spring tests.
