# ADR-0005: Open policy registry with policy-owned thresholds

**Status:** Accepted

## Context

The kata requires the design to be extensible to future complexity in interest calculation. The
shipped registry hard-coded its policies in a `Map.of` and the calculator instantiated its own
registry, while a global `age > 30` gate in `updateBalance` coupled every plan to the same
activation threshold. Adding or changing a plan meant editing the calculator and the registry.

## Decision

- Each `InterestPolicy` exposes its `planType()` and owns its age thresholds; the calculator no
  longer gates on age.
- `InterestPolicyRegistry` takes the policy list via its constructor and keys it by `planType()`.
  Policies with a null `planType()` are never registered; `NoInterestPolicy` remains the fallback
  for unknown plans.
- `TimeDepositCalculator` receives its registry via constructor injection.
- A new `bootstrap` package is the composition root: it wires the calculator, its registry, and
  the clock as CDI beans.
- CDI `Instance` discovery inside the domain was rejected because ArchUnit forbids
  `jakarta.enterprise` there — the domain stays framework-free.

## Why

- The brief requires the design to be extensible to future complexity in interest calculation; an open policy list and a pluggable registry are the smallest change that satisfies it without touching the calculator.
- Plan-owned thresholds let each future plan define its own activation age, instead of every plan sharing one global `age > 30` gate.
- Hard-coded wiring belongs in the composition root: `bootstrap` assembles the calculator, its registry, and the clock, so the domain carries no construction concerns.
- CDI discovery inside the domain was rejected to keep the domain framework-free, per the ArchUnit guard that forbids `jakarta.enterprise` there (ADR-0002).
- The calculator's arithmetic stays proven bit-identical by the 14 literal-value characterization tests, so the refactor carries no behavioural risk.

## Consequences

- Adding a plan is one policy class plus one line in the composition root; nothing in the
  calculator changes.
- The calculator's arithmetic is unchanged and proven bit-identical by the 14 literal-value
  characterization tests.
- The shipped plans reproduce the original rules exactly: basic earns above age 30, student
  between 31 and 365, premium above age 45, unknown never.
