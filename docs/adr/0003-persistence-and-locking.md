# ADR-0003: Persistence and locking

**Status:** Accepted

## Context

Deposits and withdrawals must persist in PostgreSQL with the kata's exact table shapes; the update endpoint rewrites every deposit's balance in one operation.

## Decision

Flyway **forward-only** migrations (V1 creates `timeDeposits` and `withdrawals` with the brief's columns: `NUMERIC(19,2)` money, camelCase names enforced); separate Hibernate entities per table (no Panache active record); the update-all use case takes a **pessimistic write lock** over the deposit rows inside a single transaction.

## Why

- Forward-only migrations keep the schema history simple and predictable for a greenfield service; no down-migrations to maintain.
- `NUMERIC(19,2)` stores money exactly at 2 decimals; the calculator's `double` result round-trips through the DB with ~1e-13 drift, recorded in ASSUMPTIONS.md (A11) rather than fought with re-engineering.
- Separate entities keep JPA mapping concerns out of the domain model; the domain stays Hibernate-free (ADR-0002).
- Update-all is a bulk rewrite of shared rows: two concurrent calls without a lock could double-apply interest. `SELECT … FOR UPDATE`-style pessimistic locking serializes them on the database.

## Consequences

- Scale-out caveat: the lock only helps while all writers share one PostgreSQL; multi-instance deployment needs an advisory-lock or queue strategy later.
- The API must not expose Hibernate entities directly; mappers convert to the domain/API model.
