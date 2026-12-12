# Changelog

All notable changes to this project will be documented in this file.

## [Unreleased]

### Added
- Monorepo root Maven aggregator (Java 21, Spring Boot 4.2.0, Maven wrapper) with `platform-common` and `policy-service` modules.
- `platform-common`: `Money` value object (BigDecimal, scale 2, currency validation) and shared IDs/exceptions (`PolicyId`, `ClaimId`, `DomainException`, `NotFoundException`, `ConflictException`) with unit tests.
- `policy-service`: Spring Boot skeleton with actuator health endpoint and first policy API slice (`POST /api/policies`, `GET /api/policies/{id}`) using in-memory storage, Bean Validation, and ProblemDetail error responses.
