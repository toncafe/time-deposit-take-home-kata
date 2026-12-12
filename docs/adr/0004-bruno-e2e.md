# ADR-0004: Bruno for e2e tests

**Status:** Accepted

## Context

The kata asks for an end-to-end proof of the two endpoints beyond the JVM test ladder, and a
way to smoke-test the delivered service.

## Decision

Use **Bruno** with its OpenCollection YAML format (`bruno/`) for the e2e collection.

## Why

- Collections are plain YAML files: git-native, reviewable diffs, no binary exports or
  cloud account.
- Easy to share with contributors — checkout, `docker compose up`, `bru run`.
- The CLI (`bru run`) fits a deploy pipeline's smoke-test step against the compose stack.
- The alternatives (Postman, Insomnia) are GUI/cloud-first and harder to version and
  automate.

## Consequences

- Run from `bruno/` (`(cd bruno && bru run --env compose)`) against a fresh compose stack;
  the collection documents the DB reset step.
- Assertions pin seeded literal values, so they double as a live smoke check of the seed.
