# Awin Merchant Dashboard API

Backend API powering the Awin merchant dashboard (coding assignment). It serves the three
widgets visible in the assignment screenshot for a selected merchant:

- **KPI cards** — revenue, transactions and clicks for a chosen period, each with a
  percentage change vs. the previous equivalent period.
- **Revenue trend chart** — a daily revenue series for the chosen period plus the comparison
  period's series.
- **To-do list** — outstanding work items ("Remove 246 expired offers", ...).

## Tech stack

Java 21 · Spring Boot 4.1 (WebMVC + Data JPA) · PostgreSQL (Docker Compose) · springdoc-openapi

## Running it

Prerequisites: Java 21 and Docker running (Docker Desktop on Windows).

```bash
./mvnw spring-boot:run     # Windows: .\mvnw.cmd spring-boot:run
```

Spring Boot's Docker Compose integration starts the Postgres container from `compose.yaml`
automatically. On first start a seeder populates two merchants with two years of
deterministic demo data (merchant **1001** declining — matching the screenshot's negative
KPIs — and **1002** growing); subsequent starts are no-ops.

Interactive API docs: <http://localhost:8080/swagger-ui.html>

Postman: import `AwinMerchantDashboard.postman_collection.json` from the project root — it
covers every endpoint (plus the error cases) with `baseUrl` and `merchantId` variables.

## API

Base path: `/api/v1`

| Endpoint | Powers |
|---|---|
| `GET /merchants` | Merchant selector in the header |
| `GET /merchants/{id}/metrics/{metric}?period=LAST_90_DAYS` | One KPI card (`metric` = `revenue`, `transactions` or `clicks`) |
| `GET /merchants/{id}/metrics/revenue-trend?period=LAST_MONTH` | Revenue trend chart |
| `GET /merchants/{id}/todos` | To-do list |

Each KPI card has its own period dropdown in the UI, so each metric is queried individually
and can use a different period. `period` is one of `LAST_DAY`, `LAST_7_DAYS`, `LAST_30_DAYS`,
`LAST_60_DAYS`, `LAST_90_DAYS` (rolling windows ending today) or `LAST_MONTH`, `LAST_YEAR`
(previous calendar month/year). Defaults match the screenshot's dropdowns: `LAST_90_DAYS`
for KPI cards, `LAST_MONTH` for the trend.

### Example: one KPI card

```bash
curl "localhost:8080/api/v1/merchants/1001/metrics/revenue?period=LAST_90_DAYS"
```

```json
{
  "metric": "REVENUE",
  "period": { "type": "LAST_90_DAYS", "from": "2026-04-16", "to": "2026-07-14" },
  "comparisonPeriod": { "from": "2026-01-16", "to": "2026-04-15" },
  "value": 10236.49,
  "currency": "GBP",
  "changePercent": -63.71
}
```

Count metrics (`transactions`, `clicks`) have the same shape with a whole-number `value`
and no `currency` field.

### Example: revenue trend

```bash
curl "localhost:8080/api/v1/merchants/1001/metrics/revenue-trend?period=LAST_MONTH"
```

Returns totals, `changePercent`, and two zero-filled daily series (`current`, `comparison`)
of `{ "date": "...", "revenue": ... }` points — one entry per calendar day, ready to plot.

### Errors

Errors follow RFC 7807 (`application/problem+json`): `404` for an unknown merchant,
`400` for an invalid `period` value (the response lists the allowed values).

## Design decisions

- **Raw event tables, aggregated at query time.** `transactions` and `clicks` store individual
  events; KPIs and the trend are computed with SQL `SUM`/`COUNT`/`GROUP BY`. This keeps any
  period computable without a precomputed rollup. At Awin's real scale the natural evolution is
  a pre-aggregated daily rollup table — the API contract wouldn't change.
- **Comparison-period semantics.** Rolling presets compare against the immediately preceding
  window of equal length; calendar presets compare against the previous calendar unit
  (December vs November, as in the screenshot's chart legend). The resolved ranges are echoed
  in every response so the frontend can render "Oct 14 – Jan 11 2026" without re-deriving them.
- **UTC calendar days.** All bucketing and range boundaries use UTC; the injectable `Clock`
  keeps "today" testable and deterministic.
- **`changePercent` is `null`** when the comparison baseline is zero (undefined change) —
  explicit rather than pretending it's 0 or ±100.
- **Money as `BigDecimal` (scale 2), single currency (GBP)** — a `currency` field is included
  in payloads so multi-currency support wouldn't break the contract.
- **Per-metric endpoints** rather than one dashboard payload: each card has its own period
  dropdown in the UI, so every metric must be fetchable independently with its own period.
  The initial page load is three small parallel GETs — a fair trade for independent refresh.
- **Layered structure** (`controller` / `service` / `repository` / `entity` / `dto`), with
  entities never leaking into responses.
- **Seeding**: an idempotent `ApplicationRunner` generates deterministic (fixed-seed) demo
  data; event entities use sequence-generated IDs so Hibernate can batch the inserts.

## Assumptions

- Frontend consumers are trusted; authentication/authorization is out of scope here (a real
  deployment would sit behind Awin's auth and scope merchants to the logged-in account).
- To-do counts are maintained by upstream processes and simply read here.
- Schema is managed by Hibernate `ddl-auto: update` for assignment simplicity.

## Future improvements

- Tests: unit tests for `Period`/percent-change logic, Testcontainers-backed API tests.
- Flyway migrations instead of `ddl-auto`.
- Custom `from`/`to` date-range support alongside the presets.
- Caching of aggregates (or a daily rollup table) once data volume grows.
- Pagination and mark-as-done semantics for the to-do list.
