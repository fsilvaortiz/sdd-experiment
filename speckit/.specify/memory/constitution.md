<!--
  SYNC IMPACT REPORT
  ==================
  Version change: (new) → 1.0.0
  Modified principles: N/A (initial constitution)
  Added sections:
    - Core Principles (5): API-First Design, Clean Architecture,
      Test-First, Security & Input Validation, Observability
    - Technology Standards
    - Development Workflow
    - Governance
  Removed sections: N/A
  Templates requiring updates:
    - .specify/templates/plan-template.md ✅ no changes needed
    - .specify/templates/spec-template.md ✅ no changes needed
    - .specify/templates/tasks-template.md ✅ no changes needed
  Follow-up TODOs: None
-->

# API Gestión de Tareas Constitution

## Core Principles

### I. API-First Design

- All endpoints MUST be defined in an OpenAPI 3.x specification
  before any controller code is written.
- Every public endpoint MUST include versioning in the URI path
  (e.g., `/api/v1/tasks`).
- Request and response schemas MUST be documented with examples
  and validation constraints in the OpenAPI spec.
- Breaking changes MUST increment the API major version and
  maintain the previous version during a documented deprecation
  period.
- Contract tests MUST verify that the implementation matches
  the OpenAPI specification.

### II. Clean Architecture

- The codebase MUST follow a layered structure with clear
  separation: Controller → Service → Repository.
- Domain logic MUST reside exclusively in the service layer;
  controllers handle HTTP concerns only, repositories handle
  persistence only.
- Dependencies MUST point inward: outer layers depend on inner
  layers, never the reverse. Use dependency injection via
  Spring's IoC container.
- Cross-cutting concerns (logging, security, transactions)
  MUST be implemented as aspects or filters, not inline in
  business logic.
- Each layer MUST be independently testable through interfaces
  and dependency injection.

### III. Test-First (NON-NEGOTIABLE)

- TDD is mandatory: tests MUST be written and approved before
  implementation code exists.
- The Red-Green-Refactor cycle MUST be strictly followed:
  1. Write a failing test.
  2. Write the minimum code to make it pass.
  3. Refactor while keeping tests green.
- Unit tests MUST cover all service-layer methods with isolated
  mocks for external dependencies.
- Integration tests MUST verify controller-to-database flows
  using an embedded test database (e.g., H2).
- No code MUST be merged unless all tests pass in CI.

### IV. Security & Input Validation

- All endpoints MUST validate input at the controller boundary
  using Bean Validation annotations (`@Valid`, `@NotNull`,
  `@Size`, etc.).
- Authentication and authorization MUST be enforced via
  Spring Security; no custom security filters without explicit
  justification.
- Sensitive data (passwords, tokens) MUST never appear in logs,
  error responses, or stack traces.
- SQL injection, XSS, and CSRF protections MUST be active;
  OWASP Top 10 compliance is required.
- All external input MUST be treated as untrusted and sanitized
  before processing.

### V. Observability

- Structured logging (JSON format) MUST be used in all
  environments; plain-text logging is permitted only for local
  development.
- Every API request MUST be logged with: correlation ID, HTTP
  method, path, response status, and latency.
- Health check endpoints (`/actuator/health`) MUST be exposed
  and MUST verify database connectivity at minimum.
- Exceptions MUST produce consistent error response bodies
  with a machine-readable error code, human-readable message,
  and correlation ID.
- Performance-critical operations MUST emit timing metrics
  accessible via Spring Boot Actuator.

## Technology Standards

- **Language**: Java 17+ (LTS).
- **Framework**: Spring Boot 3.x with Spring Web MVC.
- **Build tool**: Maven or Gradle (choose one and use
  consistently across all modules).
- **Database**: relational (PostgreSQL preferred); schema
  migrations managed via Flyway or Liquibase.
- **Testing**: JUnit 5, Mockito for unit tests;
  `@SpringBootTest` with H2 for integration tests.
- **Code style**: Google Java Style or project-defined
  Checkstyle rules enforced in CI.
- **Containerization**: Dockerfile MUST be provided for
  production deployments.

## Development Workflow

- All changes MUST be submitted via pull requests against the
  `main` branch.
- Every pull request MUST pass:
  1. All unit and integration tests (CI gate).
  2. Static analysis and linting checks.
  3. At least one approved code review from a team member.
- Feature branches MUST follow the naming convention
  `###-feature-name` (issue number prefix).
- Commits MUST use conventional commit messages
  (`feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `chore:`).
- Direct pushes to `main` are prohibited.

## Governance

- This constitution supersedes all other development practices.
  In case of conflict, the constitution takes precedence.
- **Amendment procedure**: Any team member MAY propose an
  amendment. Amendments MUST be documented in a pull request,
  reviewed by at least one other contributor, and include a
  migration plan for any affected code.
- **Versioning policy**: The constitution version follows
  semantic versioning (MAJOR.MINOR.PATCH).
  - MAJOR: Principle removed or fundamentally redefined.
  - MINOR: New principle or section added, or material
    expansion of existing guidance.
  - PATCH: Clarifications, wording, or typo fixes.
- **Compliance review**: All pull requests and code reviews
  MUST verify compliance with these principles. Violations
  MUST be resolved before merge.
- **Complexity justification**: Any deviation from these
  principles MUST be documented in the plan's Complexity
  Tracking table with rationale and rejected alternatives.

**Version**: 1.0.0 | **Ratified**: 2026-02-18 | **Last Amended**: 2026-02-18
