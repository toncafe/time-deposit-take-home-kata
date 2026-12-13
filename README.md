# Time Deposit Kata — Service

A Quarkus 3.40 LTS service built around the kata's `TimeDepositCalculator`, whose arithmetic is
preserved bit-identically (only its wiring was refactored), from the
[Ikigai time-deposit take-home kata](docs/KATA_BRIEF.md). It adds exactly two business
endpoints, PostgreSQL persistence, an OpenAPI contract, and a full test ladder — without
changing the calculator's numbers (proven by characterization tests with literal expected
values).

## Requirements

- JDK 17 (Temurin) — pinned via `.sdkmanrc`; the JDK 25 upgrade is a follow-up in-fork PR
- Docker + Docker Compose
- Maven — the wrapper `./mvnw` downloads its own Maven

## Run with Docker Compose

```bash
docker compose up --build -d
```

- App: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/q/swagger-ui`
- Health: `http://localhost:8080/q/health`

The compose profile seeds 10 demo deposits (all plans, boundary ages, an unknown plan,
deposits with withdrawals). `docker compose down -v` resets the database.

## Run in dev mode

```bash
docker compose up -d db        # or any postgres with DB_URL/DB_USERNAME/DB_PASSWORD set
./mvnw quarkus:dev
```

Dev mode also applies the demo seed; the test profile does not.

## Using the API via Swagger

Open `http://localhost:8080/q/swagger-ui`. The service exposes exactly two business
endpoints:

1. `GET /api/v1/time-deposits` — returns every deposit: `id`, `planType`, `balance`,
   `openedDate`, `lastInterestAppliedDate`, `withdrawals`.
2. `POST /api/v1/time-deposits/balance-updates` — applies one month of plan interest to
   every deposit. Optional query parameter `date` (ISO `yyyy-MM-dd`); when absent, today's
   date in UTC is used. Returns `200` with the updated list. An unparseable date returns
   `400` and changes nothing.

Examples:

```bash
curl localhost:8080/api/v1/time-deposits
curl -X POST 'localhost:8080/api/v1/time-deposits/balance-updates'
curl -X POST 'localhost:8080/api/v1/time-deposits/balance-updates?date=2024-02-15'
```

## Tests

```bash
./mvnw verify          # unit + characterization + ArchUnit + contract + drift tests
                       # integration tests need Docker (Testcontainers, postgres:19)
cd bruno && bru run --env compose   # e2e against a fresh compose stack (see bruno/README.md)
```

If Testcontainers fails under Rancher Desktop or colima, disable Ryuk: `TESTCONTAINERS_RYUK_DISABLED=true ./mvnw verify`.

The build writes the generated contract to `target/openapi/openapi.yaml` and `OpenApiDriftTest`
compares it against the committed `src/main/resources/openapi/v1/openapi.yaml`. When a contract
change is intentional, regenerate with `./mvnw -B -DskipTests package`, copy that file over the
committed one, and commit it. CI fails if verification mutates the tracked tree.

Why Bruno: [ADR-0004](docs/adr/0004-bruno-e2e.md).

## Design

Hexagonal architecture: `domain` (calculator, interest policies, model — framework-free,
guarded by ArchUnit), `application` (ports, use cases, UTC clock), `bootstrap` (wires the
calculator and policies), `api` (JAX-RS +
OpenAPI), `persistence` (Flyway + Hibernate ORM). See
[the ADRs](docs/adr/0001-quarkus.md) and
[the archived OpenSpec change](openspec/changes/archive/2026-12-12-001-time-deposit-api/proposal.md).

## Scope

See [ASSUMPTIONS.md](ASSUMPTIONS.md) for out-of-scope items and the reasoning behind each
decision.

## AI-assisted development

This repository was built with an agent harness — see [AI_USAGE.md](AI_USAGE.md).
