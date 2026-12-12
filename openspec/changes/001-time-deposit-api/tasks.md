# Tasks

## 1. Proposal

- [ ] 1.1 Land the OpenSpec change (proposal, design, specs, tasks) and ADRs 0001–0003 in one commit; verify `openspec validate 001-time-deposit-api --strict` passes and the human has reviewed the proposal

## 2. Scaffold

- [ ] 2.1 Scaffold a Quarkus 3.40.x codestart in a temp dir, pin the build to Java 17 (`maven.compiler.release` 17) regardless of the template's default, merge it over the flattened repo keeping `src/main/java/org/ikigaidigital` and `docs/` untouched; verify `./mvnw verify` is green on JDK 17 with the calculator classes still compiling

## 3. Characterization

- [ ] 3.1 Characterize the untouched calculator with literal-value tests covering basic/student/premium/unknown plans, ages 30/31/45/46/365/366, and half-up rounding; verify `./mvnw verify` is green and no test re-implements the calculation

## 4. Policy extraction

- [ ] 4.1 Extract InterestPolicy per plan plus registry with NoInterest fallback behind the facade, keeping the calculator's signature, in-place mutation, and double arithmetic exactly; verify characterization tests still pass unchanged

- [ ] 4.2 Add the read-only withdrawals list to TimeDeposit; verify unit tests confirm calculation ignores withdrawals

## 5. Ports and clock

- [ ] 5.1 Add application in/out ports and an injected UTC Clock for "today"; verify unit tests cover the default-date path

## 6. Persistence

- [ ] 6.1 Add Flyway V1 with the exact kata columns (NUMERIC(19,2), camelCase) and Hibernate entities for deposits and withdrawals; verify `./mvnw verify` is green and a dev-mode startup against a throwaway PostgreSQL applies V1 cleanly

- [ ] 6.2 Implement the repository with a pessimistic write lock for update-all; verify unit tests cover mapper round-trips and the service routes update-all through the lock path

## 7. REST endpoints

- [ ] 7.1 Expose GET /api/v1/time-deposits and POST /api/v1/time-deposits/balance-updates with optional date defaulting to Clock today; verify endpoint unit tests cover happy and sad paths

- [ ] 7.2 Add MicroProfile OpenAPI annotations, commit the generated openapi.yaml to a versioned path, and add a drift test that regenerates and compares; verify `./mvnw verify` is green

- [ ] 7.3 Add a contract test proving exactly two business endpoints; verify it fails if a third endpoint is added

## 8. Seed and integration tests

- [ ] 8.1 Add compose/dev-gated seed data covering all plans, boundary ages, unknown plan, and deposits with withdrawals; verify seed loads under the dev profile only

- [ ] 8.2 Write integration tests on explicit Testcontainers PostgreSQLContainer via QuarkusTestResourceLifecycleManager, happy and sad paths for both endpoints; verify `./mvnw verify` is green including migration application and concurrent update-all serialization

## 9. Docker Compose

- [ ] 9.1 Add a multi-stage Dockerfile (JDK 17 build / JRE 17 runtime) and docker-compose with postgres healthcheck and depends_on service_healthy; verify `docker compose up` serves Swagger at localhost:8080/q/swagger-ui

## 10. Bruno e2e

- [ ] 10.1 Add a Bruno collection with two requests and literal-value assertions; verify `bru run` is green against compose

## 11. CI

- [ ] 11.1 Add .github/workflows/ci.yml running `./mvnw verify` on push; verify the workflow file validates locally

## 12. ArchUnit

- [ ] 12.1 Add an ArchUnit test that the domain package imports no Quarkus/JPA/JAX-RS classes; verify it fails if a domain class adds such an import

## 13. Docs

- [ ] 13.1 Write README (run instructions, Swagger usage, scope exclusions), ASSUMPTIONS.md (A1–A14), and AI_USAGE.md (setup, models per agent, token counts, cost); verify links and commands run as written

## 14. Archive

- [ ] 14.1 Archive 001-time-deposit-api into openspec/changes/archive/ and commit final specs; verify `openspec validate` and `./mvnw verify` are green

## 15. JDK 25 upgrade

- [ ] 15.1 On branch jdk-25-upgrade, raise pom + Dockerfile to JDK 25 and open the in-fork PR; verify `./mvnw verify` is green on JDK 25

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied.
- Verify the archived result.
