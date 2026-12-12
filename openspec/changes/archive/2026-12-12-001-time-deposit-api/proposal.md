# Proposal

## Why

The time deposit calculator (`TimeDepositCalculator.updateBalance`) is correct and running in production, but it has no API and no persistence. The kata asks us to build the missing service layer around the untouched calculator: a REST API with exactly two business endpoints and a relational store, proven not to change the calculator's numbers.

The `001-` prefix emulates a tracker-ticket mapping (OpenSpec's leading-number convention for changes); the kata change is `001-time-deposit-api`.

## What Changes

- **New capability — `time-deposit`**: a REST service that lists all time deposits and applies one month of plan interest to every deposit for an optional as-of date (defaults to today, UTC).
- **Exactly two business endpoints**: `GET /api/v1/time-deposits` and `POST /api/v1/time-deposits/balance-updates`. OpenAPI and health endpoints do not count toward the two.
- **Persistence**: PostgreSQL tables `timeDeposits` and `withdrawals` (exact column sets from the kata brief), Flyway forward-only migrations, Hibernate ORM entities, seed data gated to compose/dev profiles.
- **Calculator preserved bit-identically**: characterization tests with literal expected values prove the same inputs produce the same balances; no arithmetic changes.
- **Extensibility**: interest rules extracted into per-plan policies behind a registry, keeping the public calculator behavior unchanged.
- **Hexagonal architecture**: a `domain` package free of Quarkus/JPA/JAX-RS imports, enforced by ArchUnit.
- **Contract**: MicroProfile OpenAPI annotations, generated `openapi.yaml` committed with a drift test, served at `/q/swagger-ui`.
- **Ops & tooling**: Docker Compose (PostgreSQL + app), Bruno e2e collection, GitHub Actions CI (`./mvnw verify`), README run/Swagger instructions.

## Capabilities

### New Capabilities

- `time-deposit`: everything the system must do for time deposits — retrieval, balance updates with per-plan interest rules, and persistence semantics.

### Modified Capabilities

(none — this is a greenfield service; the calculator's behavior is captured as-is inside the new capability)

## Impact

- **Code**: `src/main/java/org/ikigaidigital` gains application, API, and persistence layers; calculator classes move/expand only structurally (policies extraction), never arithmetically.
- **Build**: starter `pom.xml` replaced by a Quarkus 3.40.x LTS BOM-based POM with Maven wrapper; Java 17 is the fixed delivery baseline (JDK 25 only in the follow-up in-fork PR).
- **Data**: Flyway V1 migration, JPA entities, pessimistic write lock on update-all.
- **Tests**: characterization (literal values), unit, ArchUnit, contract, and Testcontainers integration suites.
- **Ops**: Dockerfile (multi-stage), docker-compose, CI workflow, Bruno collection, OpenAPI spec.
- **Docs**: README, `ASSUMPTIONS.md`, `AI_USAGE.md`, ADRs, archived OpenSpec change.
