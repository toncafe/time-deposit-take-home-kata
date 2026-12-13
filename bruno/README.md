# Bruno end-to-end collection

The collection uses Bruno's OpenCollection YAML format (`opencollection.yml` plus
`*.yml` request and environment files).

Two requests against the compose stack:

1. `GET /api/v1/time-deposits` — asserts the seeded deposits' literal values.
2. `POST /api/v1/time-deposits/balance-updates` (no date, so today) — asserts the
   literal balances after one month of interest.

The POST accumulates interest on every run, so reset the database first:

```bash
docker compose down -v && docker compose up -d --build
# wait until http://localhost:8080/q/health/ready returns 200
(cd bruno && bru run --env compose)
```

`bru run` resolves the collection from the working directory (Bruno CLI 4.4.0),
so it must be invoked from inside `bruno/`, not from the repository root.

On a fresh seed the assertions expect:

| id | plan    | GET balance | POST balance |
|----|---------|-------------|--------------|
| 1  | basic   | 1000.00     | 1000.00 (age 30) |
| 2  | basic   | 1000.00     | 1000.83 (age 31) |
| 3  | student | 2000.00     | 2005.00 |
| 4  | student | 2000.00     | 2005.00 (age 365) |
| 5  | student | 2000.00     | 2000.00 (age 366) |
| 6  | premium | 5000.00     | 5020.83 |
| 7  | premium | 5000.00     | 5000.00 (age 45) |
| 8  | unknown | 750.00      | 750.00 |
| 9  | basic   | 3000.00     | 3002.50 (2 withdrawals) |
| 10 | premium | 4000.00     | 4016.67 (1 withdrawal) |

The collection is manual-only: it is not wired into CI and needs a local `bru` install. It
is a supplement to `./mvnw verify`, not a replacement — the integration suite already covers
both endpoints against Testcontainers.
