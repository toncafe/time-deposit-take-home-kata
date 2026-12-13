# AI Usage

## Setup

The project was built with an **OpenCode** agent harness (config in `opencode.json`,
agent roles in `.opencode/agents/`, OpenSpec skills in `.opencode/skills/`). One
**architect** orchestrates the work and delegates to specialist subagents:

| Agent | Model | Role |
|---|---|---|
| architect (orchestrator) | `deepseek-v4-pro:0813` (default) | plans, writes OpenSpec artifacts/ADRs/docs, proposes commits, reviews acceptance |
| coder-agent | `deepseek-v4.1-flash:1017` | implements one coding subtask at a time (scaffold, API, persistence, infra) |
| test-engineer | `deepseek-v4.1-flash:1017` | characterization and unit/integration tests with literal expected values |
| build-agent | `deepseek-v4.1-flash:1017` | runs `./mvnw verify` and reports failures; never fixes code |
| reviewer | `deepseek-v4-pro:0813` (max) | read-only critique of each batch against the kata checklist |
| small tasks | `gemma4:31b` | quick lookups and checks |

Workflow: every batch is implemented by a subagent, validated by build-agent, reviewed by
reviewer, then committed atomically (conventional commits with an
`Assisted-by: opencode (<model>)` trailer) only after explicit human approval. Pushes are
human-only.

## Models

All models run via the `ollama-cloud` provider (OpenCode):

- `deepseek-v4-pro:0813` — orchestrator and reviewer (max variant)
- `deepseek-v4.1-flash:1017` — implementers and build validation
- `gemma4:31b` — small tasks

## Usage (project-scoped `opencode stats`)

Recorded 2026-12-13 after the review-fix round:

| Metric | Value |
|---|---|
| Sessions | 1 |
| Subagent runs | 57 |
| Steps | 1,290 |
| Input tokens | 2,264,008 |
| Output tokens | 770,323 |
| Cache-read tokens | 76,169,330 |
| API cost (ollama-cloud) | $3.23 |

Per model:

| Model | Steps | Input | Output | Cost |
|---|---|---|---|---|
| deepseek-v4-pro:0813 (max) | 388 | 768,702 | 249,175 | $1.99 |
| deepseek-v4.1-flash:1017 | 629 | 778,800 | 338,314 | $0.40 |
| deepseek-v4-pro:0813 (default) | 240 | 555,932 | 179,935 | $0.82 |
| gemma4:31b | 34 | 161,337 | 3,355 | $0.03 |

## Cost

- API spend above: **~$3.23** (ollama-cloud).
- Subscription: **Pro plan, $20/month**.

Total spend for this exercise is dominated by the subscription, not API usage.
