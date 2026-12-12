# Design

## Context

The Java starter carries `TimeDepositCalculator.updateBalance(List<TimeDeposit>, LocalDate)` and a mutable `TimeDeposit` (id, planType, balance, openedDate, lastInterestAppliedDate). The calculator is the source of truth; the kata brief ([`docs/KATA_BRIEF.md`](../../../docs/KATA_BRIEF.md)) fixes the API surface, the table shapes, and the constraint of exactly two business endpoints. Motivation: see proposal.md — Why.

## Goals / Non-Goals

**Goals:**
- Wrap the calculator in a Quarkus 3.40 LTS service without touching its arithmetic; characterization tests pin its numbers bit-identically.
- Hexagonal separation: pure `domain` (calculator + policies) vs `application` (ports, use cases, clock) vs `api` (JAX-RS) vs `persistence` (JPA/Flyway).
- Extensible interest rules: one policy per plan behind a registry so future plans/rules slot in without touching the facade.

**Non-Goals:**
- No auth, no pagination, no multi-currency, no withdrawal-triggered balance changes, no input validation beyond date parsing (400 on unparseable date).

## Decisions

- **Quarkus 3.40.x LTS + Maven wrapper** over Spring Boot: matches the brief, small footprint, native MicroProfile OpenAPI. **Java 17 is the fixed delivery baseline** — the build pins `maven.compiler.release` 17 regardless of the codestart's template default (Quarkus 3.40 supports 17). → ADR-0001.
- **Hexagonal layout with ports and a facade**: `domain` never imports Quarkus/JPA/JAX-RS; `application` defines in/out ports and orchestrates persistence + calculation; ArchUnit enforces the boundary. → ADR-0002.
- **Interest policies**: `InterestPolicy` per plan (Basic 1%, Student 3% with 31–365 age window, Premium 5% after 45 days) plus a `NoInterestPolicy` fallback; `TimeDepositCalculator` keeps its exact signature, in-place mutation, and `double` arithmetic (including the `new BigDecimal(interest).setScale(2, HALF_UP)` round-trip) and delegates per-deposit rule selection to a policy registry.
- **`withdrawals` read-only on `TimeDeposit`**: the domain model exposes the list so the API can return it, but no policy or calculation reads it.
- **Clock injected**: a `Clock` (UTC) supplies "today" for the optional date; tests control time without static state.
- **Persistence**: Flyway forward-only V1 with the exact brief columns (`NUMERIC(19,2)`, camelCase names); separate JPA entities mapped 1:N to `withdrawals`; update-all takes a pessimistic write lock so concurrent updates serialize on one DB transaction. → ADR-0003.
- **Two REST endpoints under `/api/v1/time-deposits`**: GET (list) and POST `/balance-updates` (optional `date`, 200 + updated list). OpenAPI via MicroProfile annotations; generated `openapi.yaml` committed to a versioned path with a drift test that regenerates and compares.
- **Testing ladder**: characterization (literal expected values, no re-implementation) → unit (policies, use case with mocked ports) → contract (exactly two business endpoints) → ArchUnit (boundary) → integration (Testcontainers PostgreSQL via `QuarkusTestResourceLifecycleManager`, happy + sad paths) → Bruno e2e.
- **Seed data** gated to compose/dev profiles only: covers all plans, boundary ages (30/31/45/46/365/366), an unknown plan, and deposits with withdrawals.

## Risks / Trade-offs

- [Double round-trip after DB storage may shift values by ~1e-13] → `NUMERIC(19,2)` storage is exact for 2dp balances; characterization tests assert literal values and document the assumption (A11).
- [Concurrent update-all could double-apply interest] → pessimistic write lock in one transaction; scale-out caveat recorded in ADR-0003.
- [Generated OpenAPI drift between annotations and committed spec] → drift test regenerates and diffs, failing the build on mismatch.
- [Testcontainers requires Docker in CI] → CI job runs `docker compose` services and `./mvnw verify`; explicit container avoids Dev Services surprises.

## Migration Plan

Greenfield: run Flyway V1 on first boot; seed rows only under compose/dev profile. Rollback: forward-only Flyway means down-migrations are not provided; the data model is additive only.

## ADRs

- [ADR-0001: Quarkus 3.40 LTS](../../../docs/adr/0001-quarkus.md)
- [ADR-0002: Hexagonal architecture](../../../docs/adr/0002-hexagonal-architecture.md)
- [ADR-0003: Persistence and locking](../../../docs/adr/0003-persistence-and-locking.md)
