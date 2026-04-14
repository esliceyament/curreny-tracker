# Currency Tracker — CI/CD Pipeline

## Project Description

A backend application built with **Spring Boot (Java 17 + Gradle)** that provides currency conversion functionality. This project includes a GitHub Actions pipeline demonstrating CI/CD practices.

## Pipeline Overview

The pipeline is defined in `.github/workflows/pipeline.yml` and contains two jobs:

### CI — Build_Test

**Trigger:** `pull_request` to `main`

This job runs automatically when a Pull Request is opened. It performs the following steps:

1. **Checkout** — clones the repository
2. **Set up JDK 17** — installs Java with Gradle caching for faster builds
3. **Build project** — compiles the source code using `./gradlew build`
4. **Run tests** — executes unit tests using `./gradlew test`
5. **Upload test report** — saves HTML test report as an artifact (available even if tests fail)
6. **Upload JAR** — saves the built JAR file as an artifact

**Purpose:** Validate that new code compiles correctly and all tests pass before merging.

### CD — Build & Deploy

**Trigger:** `push` to `main` (e.g., after merging a PR)

This job runs automatically when code is pushed to the main branch. It performs the following steps:

1. **Checkout** — clones the repository
2. **Set up JDK 17** — installs Java with Gradle caching
3. **Build final JAR** — creates a production-ready JAR using `./gradlew bootJar`
4. **Package release** — copies JAR to `dist/` folder and generates `release-info.txt` with build metadata (timestamp, commit SHA, branch, author)
5. **Simulate deployment** — prints deployment logs imitating a real server deployment (stop old instance → upload → start new instance → health check)
6. **Upload release package** — saves the `dist/` folder as a downloadable artifact

**Purpose:** Build the final artifact and simulate a deployment process.

## Artifacts

| Artifact | Job | Description |
|----------|-----|-------------|
| `test-report` | CI | HTML test results from JUnit |
| `app-jar` | CI | Compiled JAR from build |
| `release-package` | CD | Final JAR + release metadata in `dist/` |

## Tech Stack

- **Language:** Java 17
- **Framework:** Spring Boot
- **Build Tool:** Gradle
- **CI/CD:** GitHub Actions

## How to Run Locally

```bash
./gradlew build
./gradlew test
./gradlew bootJar
```
