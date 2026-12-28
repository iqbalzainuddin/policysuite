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
- PostgreSQL persistence for `policy-service` (JPA, Flyway, Postgres driver, Testcontainers; `ddl-auto=validate`): Flyway `V1__create_policy_table.sql` for `policy`/`policy_coverage` with exact `NUMERIC(19,2)` money columns and `TIMESTAMPTZ` audit columns, JPA entities/repository mapping, and DB-backed policy create/get flow (in-memory repository removed).
- Optimistic locking for policy updates: Flyway `V2__add_policy_version.sql`, `@Version` on `PolicyJpaEntity`, and `version` exposed in `PolicyResponse`.
- `PUT /api/policies/{id}` with `expectedVersion`; stale updates return `409 Conflict` ProblemDetail (`ConflictException` and optimistic-lock failures mapped at API boundary).
- Concurrency and transaction-hardening tests: lost-update race, stale detached entity, pessimistic-lock comparison, rollback proof, exception-handler mapping, and Hikari config binding.
- HikariCP development defaults in `application.yml`.
