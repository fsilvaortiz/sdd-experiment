# Research: API REST Gestión de Tareas

**Feature Branch**: `001-task-management-api`
**Date**: 2026-02-18

## Technology Decisions

### 1. Build Tool: Maven

**Decision**: Use Apache Maven as the build tool.

**Rationale**: Maven is the most widely adopted build tool for Spring Boot
projects, has excellent IDE support, and aligns with the project's emphasis
on simplicity. The `spring-boot-starter-parent` POM provides sensible
defaults for dependency management and plugin configuration.

**Alternatives considered**:
- **Gradle**: More flexible and faster for incremental builds, but adds
  Groovy/Kotlin DSL complexity. Maven's declarative XML is simpler for a
  straightforward API project with no custom build logic.

### 2. Database Migration: Flyway

**Decision**: Use Flyway for database schema migrations.

**Rationale**: Flyway uses plain SQL migration files with a simple
versioning scheme (`V1__description.sql`). It integrates natively with
Spring Boot via `spring-boot-starter-flyway` and requires no additional
configuration beyond placing migration files in `src/main/resources/db/migration/`.

**Alternatives considered**:
- **Liquibase**: More powerful (XML/YAML/JSON changelog formats, rollback
  support), but overkill for a single-table schema. Flyway's simplicity
  is preferred.

### 3. Database: PostgreSQL (prod) + H2 (test)

**Decision**: PostgreSQL for production, H2 in-memory for tests.

**Rationale**: PostgreSQL is the constitution's preferred relational
database. H2 in PostgreSQL compatibility mode provides fast, isolated test
execution without external dependencies. Spring profiles (`application.yml`
vs `application-test.yml`) switch between databases transparently.

**Alternatives considered**:
- **Testcontainers with PostgreSQL**: Higher fidelity but slower test
  execution and requires Docker in CI. For a simple single-table schema,
  H2 compatibility mode is sufficient.

### 4. JSON Structured Logging: Logback + Logstash Encoder

**Decision**: Use `logstash-logback-encoder` for JSON-formatted logs.

**Rationale**: Spring Boot uses Logback by default.
`logstash-logback-encoder` adds JSON output with zero configuration beyond
a Logback appender. Satisfies Constitution Principle V (Observability)
requirement for structured logging.

**Alternatives considered**:
- **Log4j2 JSON Layout**: Would require replacing the default Logback
  dependency. No benefit for this use case.

### 5. API Versioning: URI Path

**Decision**: Version APIs via URI path prefix `/api/v1/`.

**Rationale**: Constitution Principle I mandates URI path versioning. This
is the most explicit and cacheable approach. All endpoints will be under
`/api/v1/tasks`.

**Alternatives considered**:
- **Header versioning** (`Accept: application/vnd.api.v1+json`): More
  RESTful in theory but harder to test, debug, and document. Constitution
  explicitly specifies URI path.

### 6. Error Response Format

**Decision**: Standardized error response body with `errorCode`,
`message`, and `correlationId` fields.

**Rationale**: Constitution Principle V requires consistent error responses
with machine-readable codes, human-readable messages, and correlation IDs.
A `GlobalExceptionHandler` using `@RestControllerAdvice` centralizes all
error mapping.

**Alternatives considered**:
- **RFC 7807 Problem Details**: More standardized but adds a dependency
  (`spring-web` supports it natively in Spring 6+). Could be adopted later
  but the simpler custom format satisfies all constitution requirements.

### 7. Idempotent Completion Operation

**Decision**: Use `PATCH /api/v1/tasks/{id}/complete` as the completion
endpoint. The operation reads the current task state; if already completed,
it returns the task unchanged with a success status.

**Rationale**: PATCH semantics indicate a partial update (only the
`completed` field changes). The idempotency is achieved at the service
layer: `if (!task.isCompleted()) task.setCompleted(true)`. No conditional
logic needed in the response — the client always receives the current task
state with a success response.

**Alternatives considered**:
- **PUT /api/v1/tasks/{id}** with full body: Overly broad for a single
  field change and opens the door to unintended field updates.
- **POST /api/v1/tasks/{id}/complete**: POST is not inherently idempotent,
  which conflicts with the spec's idempotency requirement semantics.

### 8. Correlation ID Implementation

**Decision**: Servlet filter (`CorrelationIdFilter`) that reads
`X-Correlation-Id` from the request header or generates a UUID if absent.
The ID is placed in Logback MDC and included in all log entries and error
responses.

**Rationale**: Filter-based approach is a cross-cutting concern (Principle
II: not inline in business logic). MDC integration ensures all downstream
log entries automatically include the correlation ID.

## Resolved Unknowns

No NEEDS CLARIFICATION items remained from the Technical Context. All
technology choices were derived from the Constitution's Technology Standards
section and validated against the feature spec's requirements.

## Dependencies Summary

| Dependency | Version | Purpose |
|------------|---------|---------|
| spring-boot-starter-web | 3.x | REST API framework |
| spring-boot-starter-data-jpa | 3.x | JPA/Hibernate ORM |
| spring-boot-starter-validation | 3.x | Bean Validation (JSR 380) |
| spring-boot-starter-actuator | 3.x | Health checks, metrics |
| flyway-core | latest | Database migrations |
| postgresql | latest | Production database driver |
| h2 | latest | Test database |
| logstash-logback-encoder | latest | JSON structured logging |
| spring-boot-starter-test | 3.x | JUnit 5 + Mockito + MockMvc |
