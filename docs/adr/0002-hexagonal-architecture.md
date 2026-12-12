# ADR-0002: Hexagonal architecture

**Status:** Accepted

## Context

The brief prefers hexagonal architecture, the interest calculation must stay extensible for future plan complexity, and the calculator must remain untouched and framework-free.

## Decision

Layers: **domain** (calculator, interest policies, model) → **application** (in/out ports, use cases, injected UTC clock) → **api** (JAX-RS) and **persistence** (JPA/Flyway) adapters. ArchUnit enforces that `domain` never imports Quarkus, JPA, or JAX-RS classes.

## Why

- The calculator stays a pure, dependency-free core — provably unchanged by the kata's characterization tests.
- Ports let tests drive the use case with in-memory fakes (no HTTP, no DB) and keep the JAX-RS layer thin.
- A policy registry (`InterestPolicy` per plan + `NoInterestPolicy` fallback) makes adding future plan types a one-class change instead of editing the calculator's conditionals.
- ArchUnit turns "domain purity" from a convention into a failing test.

## Consequences

- Slightly more classes (ports, adapters, mappers) than a flat CRUD layout — accepted for the testability and extensibility guarantees.
- `TimeDepositCalculator.updateBalance(List<TimeDeposit>, LocalDate)` keeps its exact signature and in-place mutation; policies only replace the internal per-plan arithmetic without changing results.
