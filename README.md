# Currency Exchange Rate Tracker

Spring Boot REST API that automatically fetches and caches live currency exchange rates every hour.

**Specialty:** Backend Engineering (Java / Spring Boot)

---

## CI/CD Pipeline

### How it works

| Job | Trigger | What it does |
|---|---|---|
| `Build_Test` | `pull_request` → main | Build, run tests, upload test report + JAR as artifacts |
| `Build_Deploy` | `push` → main | Build final JAR, package into `dist/`, simulate deployment |

### CI — Build_Test

Runs on every pull request to `main`. Validates that the code compiles and all tests pass before merging.

Steps:
1. Checkout code
2. Set up JDK 17
3. Build project (`./gradlew build`)
4. Run tests (`./gradlew test`)
5. Upload test HTML report as artifact
6. Upload compiled JAR as artifact

### CD — Build_Deploy

Runs only when code is pushed (merged) to `main`. Simulates a production deployment.

Steps:
1. Checkout code
2. Build final JAR (`./gradlew bootJar`)
3. Package into `dist/` folder with `release-info.txt` (commit, branch, author, timestamp)
4. Simulate deployment — prints step-by-step deployment logs with health check
5. Upload `dist/` as release artifact

---

## REST API — 4 Endpoints

| Method | URL | Description |
|---|---|---|
| GET | `/api/rates` | All exchange rates (base: USD) |
| GET | `/api/rates/{currency}` | Rate for a specific currency |
| GET | `/api/rates/convert?from=USD&to=AZN&amount=100` | Currency conversion |
| GET | `/api/rates/last-updated` | Timestamp of last cache refresh |

---

## Key Technical Idea

**Scheduled in-memory caching** — the service fetches live rates from [open.er-api.com](https://open.er-api.com) on startup and refreshes every hour via `@Scheduled`. All API requests are served from an `AtomicReference` cache with zero external latency per request.

---

## Run locally

```bash
./gradlew bootRun
```

## Run with Docker

```bash
docker build -t currency-tracker .
docker run -p 8080:8080 currency-tracker
```
