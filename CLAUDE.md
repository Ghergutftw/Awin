# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

Backend API for the Awin Merchant Dashboard coding assignment (spec: the PDF in the project
root). It serves the dashboard's three widgets per merchant: KPI cards (revenue / transactions /
clicks with % change vs. a comparison period), a daily revenue-trend chart, and a to-do list.
Spring Boot 4.1, Java 21, PostgreSQL. `README.md` documents the API surface and the reasoning
behind design decisions — keep it in sync when changing endpoints or semantics.

## Commands

```powershell
.\mvnw.cmd spring-boot:run   # run the app (requires Docker running)
.\mvnw.cmd -q compile        # compile; while the app runs, devtools hot-restarts it on recompile
```

- Postgres is started automatically from `compose.yaml` by `spring-boot-docker-compose` on a
  random host port — never hardcode a datasource URL.
- There is no test suite (deliberately descoped; listed in README as future work). The
  placeholder context test was removed because it cannot load without a database.
- Manual verification: Swagger UI at `http://localhost:8080/swagger-ui.html`, or import
  `AwinMerchantDashboard.postman_collection.json` into Postman.
- The dev loop used here: keep `spring-boot:run` going in the background, edit, `mvnw -q compile`,
  wait a few seconds for the devtools restart, then curl `http://localhost:8080/api/v1/...`.

## Architecture

Layer-based packages under `com.example.awinplayground` (a deliberate user preference —
`controller` / `service` / `repository` / `entity` / `dto` / `common` / `config` / `exception` /
`seed`). Entities never appear in responses; controllers return `dto` records only.

The core domain logic lives in two places:

- **`common.Period` + `common.DateRange`** — all date math. `Period` presets mirror the UI
  dropdowns: rolling windows (`LAST_DAY`, `LAST_7_DAYS`, `LAST_30_DAYS`, `LAST_60_DAYS`,
  `LAST_90_DAYS`) end on "today" inclusive; `LAST_MONTH`/`LAST_YEAR` are previous *calendar*
  units. `resolveComparison` defines what "% change" compares against: rolling → the preceding
  window of equal length, calendar → the previous calendar unit. Every response echoes both
  resolved ranges so the frontend never re-derives dates. All bucketing uses UTC day boundaries
  via the injectable `Clock` bean (`config.ClockConfig`) — "today" must always come from that
  clock, never `LocalDate.now()`.
- **`service.MetricsService`** — computes KPI values and the trend from raw event tables
  (`transactions`, `clicks`) with SQL aggregation at query time; there is no rollup table.
  `changePercent` is `null` when the comparison baseline is zero. Money is `BigDecimal`
  scale 2, GBP only. Trend series are zero-filled per calendar day, so the trend total for a
  period must always equal the KPI revenue for that same period.

API shape: each KPI is fetched individually (`GET /api/v1/merchants/{id}/metrics/{metric}`,
metric = `revenue|transactions|clicks`) because each dashboard card has its own period dropdown.
`/metrics/revenue-trend` coexists with `/metrics/{metric}` — Spring's exact-path precedence
keeps them from colliding. Errors are RFC 7807 `ProblemDetail` via
`exception.GlobalExceptionHandler` (404 unknown merchant, 400 invalid enum listing allowed
values).

Non-obvious wiring:

- `config.WebConfig` registers `ApplicationConversionService` formatters because Spring Boot 4's
  MVC binding is otherwise exact-match for enums — lowercase path/query values like
  `/metrics/revenue` or `?period=last_7_days` bind only because of this.
- `seed.DataSeeder` populates two years of deterministic fixed-seed demo data on first start and
  skips when merchants exist. Schema comes from `ddl-auto: update`, so to re-seed (or after an
  entity change that `update` can't apply), delete the Postgres container and restart the app.
  Merchant 1001 ("Example Merchant") has declining activity to match the assignment screenshot's
  negative KPIs; 1002 grows.
- Event entities use sequence-generated IDs (not IDENTITY) specifically so Hibernate can batch
  the seeder's inserts (`hibernate.jdbc.batch_size` in `application.yaml`).
- User-facing strings with number formatting (e.g. `TodoType` titles) must pin a locale
  (`Locale.UK`) — the dev machine's default locale produces "1.031" instead of "1,031".
