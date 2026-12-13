# ADR-0006: Quarkus-managed JUnit Jupiter 6

**Status:** Accepted

## Context

The guide specified JUnit 5 while the Quarkus 3.40.2 platform BOM manages the test stack,
resolving JUnit Jupiter 6.1.3 through `quarkus-junit`.

## Decision

Keep the Quarkus-managed Jupiter 6 test stack and record the actual resolved version in the
project guide instead of pinning JUnit 5.

## Why

- The platform BOM is the source of truth for a Quarkus LTS test stack; pinning JUnit 5 would
  fight the managed dependency set for no behavioural gain.
- All tests run green on the managed stack; the test sources only use the stable Jupiter API.

## Consequences

- The documented test stack must track the BOM's managed Jupiter version.
- `archunit-junit5` 1.5.1 continues to run on the Jupiter engine and stays under observation for
  upstream compatibility.
