
# Branching Model

## Strategy

Ledger follows a simplified GitHub Flow suitable
for individual software development.

## Branch Rules

- The main branch represents a stable version.
- Independent changes are developed on feature branches.
- Each feature is built and tested before merging.
- Changes are merged through pull requests.
- Failed CI checks must be resolved before merging.

## Planned Branches

- feature/build-quality
- feature/domain
- feature/cli
- feature/persistence
- feature/reporting
- feature/quality
- docs/final-delivery

## Commit Convention

- feat: new functionality
- fix: bug fixes
- test: automated tests
- docs: documentation
- chore: maintenance
- build: build configuration

## Release Strategy

Stable releases use semantic versioning.
The target release for CA1 is v1.0.0.
