# ADR-0001: Quarkus 3.40 LTS

**Status:** Accepted

## Context

The kata demands a REST API around the untouched calculator, an OpenAPI/Swagger contract, Docker delivery, and PostgreSQL. We must pick one JVM framework.

## Decision

Use **Quarkus 3.40.x LTS** with the Maven wrapper.

## Why

- LTS stream: supported and stable for the lifetime of this exercise.
- MicroProfile OpenAPI annotations generate the spec; SmallRye serves Swagger UI at `/q/swagger-ui` with zero extra wiring.
- One BOM-managed POM for REST, JPA/Hibernate, Flyway, Testcontainers, and testing.
- Dev mode, config profiles (dev/compose/test), and native-friendly packaging make the local and CI story simple.
- The alternative, Spring Boot 3.x, was excluded: heavier default stack, more manual wiring for the OpenAPI/spec-commit workflow, and no kata advantage.

## Consequences

- **Java 17 is the fixed delivery baseline**: `.sdkmanrc`, the Maven compiler release, and the Docker runtime image all pin 17. This overrides the handoff's fallback of adopting a higher codestart floor — the project ships on JDK 17 even if the scaffold template defaults to a newer Java (Quarkus 3.40 runs on 17).
- JDK 25 upgrade is a follow-up in-fork PR, not part of the main line.
