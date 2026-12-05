# Ledger — Personal Expense Tracker

A reliable, cross-platform command-line application for personal expense management, developed in Kotlin with an automated software delivery toolchain.

## Features

- Add, list, edit and delete expense records.
- Filter expenses by category.
- Calculate total expenditure.
- Generate monthly reports with category breakdowns.
- Display chronological spending history and terminal bar charts.
- Persist expense records automatically in JSON.
- Validate user input and provide clear error messages.

## Technology Stack

| Component | Technology |
|---|---|
| Language | Kotlin 2.2.21 |
| Runtime | Java 21 |
| Build System | Gradle 8.14 |
| CLI Framework | Clikt 5.0.3 |
| Persistence | Gson 2.11.0 |
| Testing | JUnit 5 |
| Code Coverage | JaCoCo 0.8.13 |
| Static Analysis | Detekt 1.23.8 |
| CI/CD | GitHub Actions |
| Version Control | Git and GitHub |

## Getting Started

### Prerequisites

- Java Development Kit 21
- Git

Gradle does not need to be installed separately because the Gradle Wrapper is included.

### Clone and Build

```bash
git clone https://github.com/tevnei/ledger.git
cd ledger
./gradlew clean build
```

On Windows:

```powershell
.\gradlew.bat clean build
```

### Run the Application

Linux:

```bash
./gradlew run --args="--help"
```

Windows:

```powershell
.\gradlew.bat run --args="--help"
```

## Command Reference

| Command | Description |
|---|---|
| add | Create a new expense |
| list | Display expense records |
| edit | Update an existing expense |
| delete | Remove an expense |
| total | Calculate total expenditure |
| summary | Generate a monthly report |
| history | Display monthly spending history |

### Example Commands

```bash
ledger add --amount 35.50 --category FOOD
ledger list
ledger list --category FOOD
ledger total
ledger summary --month 2026-12
ledger history
```

The `ledger` command is available through the packaged application launcher.

### Supported Categories

FOOD, TRANSPORT, SHOPPING, ENTERTAINMENT, EDUCATION, HEALTH, OTHER.

## Architecture

Ledger follows a layered architecture that separates command-line interaction, business logic, persistence and reporting.

```text
CLI Layer
    |
    v
Expense Service
    |
    +-- Domain Model
    |
    +-- Repository Interface
    |       |
    |       +-- JSON Repository
    |
    +-- Reporting Service
```

### Design Decisions

- BigDecimal preserves monetary precision.
- UUID provides unique identifiers for expense records.
- LinkedHashMap supports efficient record lookup while preserving insertion order.
- EnumMap supports category-based aggregation.
- TreeMap maintains chronological ordering of monthly reports.
- Repository abstraction separates persistence from business logic.
- Temporary file writing and atomic replacement reduce the risk of data corruption.

## Data Persistence

Expense records are stored in:

```text
~/.ledger/expenses.json
```

The storage location is outside the project directory to prevent personal financial records from being accidentally committed.

## Testing and Quality Assurance

The verified quality engineering baseline achieved the following results:

| Metric | Result |
|---|---:|
| Automated tests | 59 |
| Failed tests | 0 |
| Test success rate | 100% |
| Instruction coverage | 95% |
| Line coverage | 93.4% |
| Branch coverage | 86% |
| Detekt findings | 0 |

### Quality Gates

- Minimum line coverage: 90%.
- Minimum branch coverage: 80%.
- No unresolved Detekt findings.
- All automated tests must pass.

### Quality Reports

Generated reports are available at:

```text
build/reports/tests/test/index.html
build/reports/jacoco/test/html/index.html
build/reports/detekt/detekt.html
```

## Continuous Integration and Delivery

GitHub Actions provides:

- Windows and Linux matrix builds.
- Automated testing and static analysis.
- Coverage verification.
- Distribution packaging.
- Packaged application smoke tests.
- Quality report archiving.
- Tag-triggered release publishing.
- SHA-256 checksum generation.

[View GitHub Actions](https://github.com/tevnei/ledger/actions)

## Distribution

Generate a standalone application distribution:

```bash
./gradlew distZip
```

The ZIP package is generated in `build/distributions/`.

Extract the archive and run the launcher in the `bin` directory. Java 21 is required.

Official releases are available through the [GitHub Releases page](https://github.com/tevnei/ledger/releases).

## Development Workflow

The project uses GitHub Flow with feature branches, meaningful commits, pull requests and automated integration checks.

Further documentation:

- [Branching Model](docs/branching-model.md)
- [Development Log](docs/development-log.md)

## Reflection

The development toolchain supports a systematic approach to software engineering. Feature branches isolate changes, automated tests verify behaviour, and static analysis identifies maintainability problems before delivery.

Coverage analysis guided the addition of targeted CLI and persistence tests. Automated quality gates help prevent regressions, while cross-platform builds and distribution smoke tests improve confidence in software delivery.

## Current Limitations

- Concurrent modification of the same data file is not supported.
- Reports are displayed in the terminal.
- Some defensive exception-handling paths remain untested.
- The application entry point is not directly covered by the current test suite.

## References

- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [Gradle Documentation](https://docs.gradle.org/)
- [Clikt](https://ajalt.github.io/clikt/)
- [Gson](https://github.com/google/gson)
- [JUnit 5](https://junit.org/junit5/docs/current/user-guide/)
- [JaCoCo](https://www.jacoco.org/jacoco/)
- [Detekt](https://detekt.dev/)
- [GitHub Actions](https://docs.github.com/en/actions)
