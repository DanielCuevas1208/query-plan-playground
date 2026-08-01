# Query Plan Playground

Explore how PostgreSQL turns SQL into scans, joins, sorts, and result estimates.

## Value

This supporting project turns bundled PostgreSQL plan snapshots into navigable trees with cost and row evidence.

The interface links each node to a short explanation rule. It keeps planner choices visible during database study.

The first release stays compact. It loads fixtures, explains common operators, and needs no credentials or live database.

## Architecture

| Area | Responsibility |
| --- | --- |
| `PlanCatalog` | Loads validated plan fixtures from the classpath. |
| `PlanExplainer` | Walks each tree and applies deterministic rules. |
| `PlanController` | Serves summaries and detailed plan views. |
| `static/` | Provides the browser tree and node inspector. |
| `db/` | Defines optional PostgreSQL tables, indexes, and sample rows. |

The API separates fixture loading from explanation rules. The browser consumes the same JSON used by tests.

## Setup

### Prerequisites

- Install Java 21 or newer.
- Install Maven 3.9 or newer.
- Install Docker Desktop for the optional PostgreSQL fixture database.

Run these commands from the repository root.

```powershell
mvn spring-boot:run
```

Open `http://localhost:8080` in a browser.

The primary demo reads classpath fixtures. PostgreSQL is not required to run the application.

Start the optional PostgreSQL fixture database with this command.

```powershell
docker compose up -d
```

The database uses local sample values. Do not use this compose configuration for production data.

Stop the optional database with this command.

```powershell
docker compose down
```

## API

List available fixtures.

```powershell
curl http://localhost:8080/api/plans
```

```json
[
  {
    "id": "customer-orders",
    "name": "Find orders for one customer",
    "summary": "An indexed lookup uses a nested loop to find related orders."
  },
  {
    "id": "daily-sales-summary",
    "name": "Summarize daily sales",
    "summary": "A hash join combines broad table scans before sorting the summary."
  }
]
```

Fetch one tree and its explanations.

```powershell
curl http://localhost:8080/api/plans/customer-orders
```

A compact view of the response looks like this.

```text
id: customer-orders
root rule: Nested loop join
explained nodes: 3
root evidence: Cost 0.42..12.77 | estimated rows 5 | actual rows 5 | actual time 0.21 ms
```

## Test status

Run the full verification command.

```powershell
mvn verify
```

Status: Core compilation, fixture parsing, JavaScript syntax, and a manual rule check passed.

Full Maven verification was not run because Maven is unavailable in this workspace.

The test suite covers fixture loading, tree traversal order, scan rules, join rules, and stable evidence formatting.

## Limitations

- The release reads checked-in snapshots. It does not run `EXPLAIN` against a live database.
- Rules cover common scan, join, sort, hash, and aggregate nodes.
- Rules do not replace PostgreSQL planner documentation.
- Fixture timings are sample values. They are not benchmark results.
- The browser does not yet compare two plans side by side.

## Roadmap

- Release 2: Import a PostgreSQL `EXPLAIN (FORMAT JSON)` file.
- Release 3: Highlight estimate and actual-row differences.
- Release 4: Add an optional read-only live database adapter.
- Release 5: Compare alternative plans with shared node paths.

Each roadmap item remains an independent release.

