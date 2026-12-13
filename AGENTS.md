# Time Deposit Kata — Agent Guide

## Stack

- **Java 17** base (JDK 25 lands in a follow-up in-fork PR; if the Quarkus 3.40 codestart reports a higher minimum Java, use that floor instead), **Quarkus 3.40.x LTS**, **Maven** (`./mvnw`)
- **PostgreSQL** (Docker Compose), **Flyway** (forward-only), **Hibernate ORM** (no Panache active record)
- **JUnit Jupiter 6 (Quarkus-BOM-managed) + AssertJ**, **Testcontainers** for integration tests
- OpenAPI contract from MicroProfile annotations, generated spec committed, served by SmallRye at `/q/swagger-ui`

## Source of truth

- The kata calculator code wins over any prose. Preserve its numbers bit-identically.
- Characterization tests assert **literal expected values**; never re-implement the calculation inside tests.

## Hard rules

- **Exactly two business endpoints.** OpenAPI and health do not count.
- **Hexagonal**: the `domain` package must not import Quarkus, JPA, or JAX-RS. ArchUnit enforces this.
- **Atomic conventional commits**: imperative subject, ≤ 50 chars, body only when needed, every commit builds green (`mvn verify`).
- Commit trailer: `Assisted-by: opencode (<model>)` with the real model that produced the change.
- **Never commit without explicit human approval. Never push — pushes are human-only.**
- Comments default to zero; one line max, why-not-what.
- Unknown plan types persist and earn nothing (A9). No auth, no pagination (A13).
- `.tmp/` artifacts stay gitignored.
- **OpenSpec**: one change `001-time-deposit-api`; proposal first, applied through implementation, archived at the end.
- Decisions are recorded as ADRs in `docs/adr/`; ambiguities go to `ASSUMPTIONS.md`.

## Test conventions

- Unit tests: JUnit Jupiter (BOM-managed) + plain Mockito where needed; no QuarkusTest required.
- Integration tests: `@QuarkusTest` against an explicit Testcontainers PostgreSQL container via `QuarkusTestResourceLifecycleManager`. Do not rely on Dev Services.
- Never accept HTTP 500 as valid in test helpers. Happy and sad paths for every endpoint.
