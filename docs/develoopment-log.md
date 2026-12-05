
# Development Log

## 2026-12-04 — Project Foundation

### Completed

- Created the local Gradle project.
- Established the GitHub repository.
- Created the initial commit.
- Configured Kotlin JVM and JDK 21.
- Implemented the application entry point.
- Ran the application and initial JUnit test.

### Design Decisions

- Kotlin is used as the required programming language.
- Gradle Wrapper supports reproducible builds.
- GitHub Flow provides an organised development workflow.
- JUnit 5 supports automated testing.

### Current Tasks

- Verify the GitHub Actions workflow.
- Review and merge the foundation branch.

## 2026-12-04 — Domain Development

### Completed
- Implemented the Expense data model.
- Defined expense categories using an enum.
- Implemented expense management operations.
- Added unit tests and parameterized tests.

### Design Decisions
- BigDecimal ensures accurate monetary calculations.
- UUID provides unique expense identifiers.
- LinkedHashMap supports efficient lookup while
  preserving insertion order.
- Business logic is separated from user interaction.

### Current Limitations
- Expense records are stored in memory.
- CLI and persistent storage are not yet implemented.

## 2026-12-04 — CLI Development

### Completed
- Integrated Clikt for command-line parsing.
- Implemented add, list, edit, delete and total commands.
- Added command-line parsing and validation tests.

### Design Decisions
- Clikt simplifies argument parsing and help generation.
- CLI logic is separated from business logic.
- Invalid input is handled through clear error messages.

### Current Limitations
- Data is not retained between program executions.

## 2026-12-04 — Data Persistence

### Completed
- Implemented the ExpenseRepository interface.
- Implemented JSON-based persistent storage using Gson.
- Integrated persistent storage with the expense service.
- Added seven persistence and error-handling tests.

### Design Decisions
- Repository abstraction separates storage from business logic.
- Monetary values are stored as strings to preserve precision.
- Temporary files and atomic replacement reduce data corruption risks.
- User data is stored outside the project directory.
- Failed storage operations do not modify the service state.

### Current Limitations
- Concurrent file modifications are not supported.
- Monthly reporting has not yet been implemented.

## 2026-12-04 — Quality Engineering

### Completed
- Integrated JaCoCo code coverage reporting.
- Integrated Detekt static analysis into the Gradle build.
- Resolved all 37 initial static analysis findings.
- Refactored exception handling and named constants.
- Added targeted CLI and persistence validation tests.
- Verified all 59 test cases successfully.

### Quality Results
- Test success rate: 100%.
- Instruction coverage: 95%.
- Line coverage: 93.4%.
- Branch coverage: 86%.
- Static analysis findings: 0.

### Design Decisions
- Addressed static analysis findings without disabling rules.
- Prioritised meaningful behavioural and boundary tests.
- Integrated quality checks into the automated build.

### Current Limitations
- The application entry point is not directly covered by tests.
- Some defensive error-handling branches remain untested.

## 2026-12-04 — CI/CD Enhancement

### Completed
- Configured automated coverage quality gates.
- Introduced configurable application versioning.
- Configured Windows and Linux CI builds.
- Configured automated quality report archiving.
- Implemented distribution packaging and smoke tests.
- Configured tag-triggered releases and SHA-256 checksums.
- Verified the packaged application locally.

### Design Decisions
- Coverage gates prevent regression in test quality.
- Matrix builds verify cross-platform compatibility.
- Archived reports provide reproducible quality evidence.
- Version tags trigger consistent software delivery.
- SHA-256 checksums support distribution integrity verification.

### Current Status
- Local distribution verification completed.
- Remote pipeline and automated release require verification.

## 2026-12-05 — Final Delivery Preparation

### Completed
- Completed the project README.
- Documented application usage and software architecture.
- Recorded verified testing and analysis results.
- Updated CI/CD action versions.
- Prepared the project for its first official release.

### Verified Engineering Results
- 59 automated tests passed.
- 95% instruction coverage.
- 93.4% line coverage.
- 86% branch coverage.
- Zero Detekt findings.
- Successful Windows and Linux builds.
- Successful distribution smoke tests.

### Release Plan
- Merge final documentation through a pull request.
- Verify the final main branch build.
- Publish version v1.0.0 through the release pipeline.