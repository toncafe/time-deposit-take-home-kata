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

Recorded at the end of the mainline implementation:

| Metric | Value |
|---|---|
| Sessions | 1 |
| Subagent runs | 31 |
| Steps | 777 |
| Input tokens | 1,241,561 |
| Output tokens | 435,642 |
| Cache-read tokens | 48,685,895 |
| API cost (ollama-cloud) | $1.66 |

Per model:

| Model | Steps | Input | Output | Cost |
|---|---|---|---|---|
| deepseek-v4-pro:0813 (max) | 207 | 327,345 | 108,240 | $0.95 |
| deepseek-v4-pro:0813 (default) | 135 | 283,355 | 81,188 | $0.39 |
| deepseek-v4.1-flash:1017 | 417 | 548,461 | 245,014 | $0.30 |
| gemma4:31b | 18 | 82,400 | 1,200 | $0.02 |

## Cost

- API spend above: **~$1.66** (ollama-cloud).
- Subscription: **Pro plan, $20/month**.

Total spend for this exercise is dominated by the subscription, not API usage.
