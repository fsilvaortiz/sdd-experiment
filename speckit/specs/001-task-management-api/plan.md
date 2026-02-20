# Implementation Plan: API REST Gestión de Tareas

**Branch**: `001-task-management-api` | **Date**: 2026-02-18 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/001-task-management-api/spec.md`

## Summary

Build a REST API for task management using Java 17 and Spring Boot 3.x.
The API provides five operations: create task (title required, description
optional), list all tasks, get task by ID, mark task as completed
(idempotent), and delete task. Input validation and structured error
responses are required. No authentication for this initial version.

## Technical Context

**Language/Version**: Java 17 (LTS)
**Primary Dependencies**: Spring Boot 3.x (Spring Web MVC, Spring Data JPA,
Bean Validation)
**Storage**: PostgreSQL (production), H2 (tests); Flyway for migrations
**Testing**: JUnit 5, Mockito (unit); @SpringBootTest + H2 (integration)
**Target Platform**: Linux server (containerized)
**Project Type**: Single project (API-only, no frontend)
**Build Tool**: Maven
**Performance Goals**: < 2s response time for all operations with up to
1000 tasks (per SC-001, SC-002)
**Constraints**: No authentication required (spec assumption), no
pagination (initial version), JSON only
**Scale/Scope**: Single-user or internal use, up to 1000 tasks

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Gate | Status | Notes |
|-----------|------|--------|-------|
| I. API-First Design | OpenAPI spec defined before controllers | PASS | contracts/openapi.yaml generated in Phase 1 |
| I. API-First Design | URI versioning (`/api/v1/...`) | PASS | All endpoints under `/api/v1/tasks` |
| I. API-First Design | Contract tests verify OpenAPI compliance | PASS | Planned in task list |
| II. Clean Architecture | Controller → Service → Repository layers | PASS | Structure defined below |
| II. Clean Architecture | Domain logic in service layer only | PASS | Controllers handle HTTP only |
| II. Clean Architecture | Each layer independently testable | PASS | Interfaces + DI |
| III. Test-First | Tests written before implementation | PASS | TDD enforced in task ordering |
| III. Test-First | Unit tests for all service methods | PASS | Planned per user story |
| III. Test-First | Integration tests with H2 | PASS | Planned per user story |
| IV. Security & Input Validation | Bean Validation on all endpoints | PASS | @Valid + @NotBlank + @Size |
| IV. Security & Input Validation | Auth via Spring Security | DEVIATION | No auth required per spec |
| IV. Security & Input Validation | OWASP Top 10 compliance | PASS | Spring Boot defaults + validation |
| V. Observability | Structured logging (JSON) | PASS | Logback JSON encoder |
| V. Observability | Request logging with correlation ID | PASS | MDC filter planned |
| V. Observability | Health check endpoint | PASS | Spring Boot Actuator `/actuator/health` |
| V. Observability | Consistent error response bodies | PASS | GlobalExceptionHandler with error code + message + correlation ID |

## Project Structure

### Documentation (this feature)

```text
specs/001-task-management-api/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── contracts/           # Phase 1 output
│   └── openapi.yaml
└── tasks.md             # Phase 2 output (/speckit.tasks command)
```

### Source Code (repository root)

```text
src/main/java/com/example/taskapi/
├── TaskApiApplication.java
├── controller/
│   └── TaskController.java
├── dto/
│   ├── CreateTaskRequest.java
│   ├── TaskResponse.java
│   └── ErrorResponse.java
├── exception/
│   ├── TaskNotFoundException.java
│   └── GlobalExceptionHandler.java
├── filter/
│   └── CorrelationIdFilter.java
├── model/
│   └── Task.java
├── repository/
│   └── TaskRepository.java
└── service/
    ├── TaskService.java
    └── TaskServiceImpl.java

src/main/resources/
├── application.yml
├── application-test.yml
└── db/migration/
    └── V1__create_tasks_table.sql

src/test/java/com/example/taskapi/
├── controller/
│   └── TaskControllerIntegrationTest.java
├── service/
│   └── TaskServiceTest.java
└── contract/
    └── TaskApiContractTest.java
```

**Structure Decision**: Single Spring Boot project with standard Maven
layout. No frontend needed — this is an API-only service. The layered
structure (controller/service/repository) satisfies Constitution Principle
II (Clean Architecture). The `dto` package separates API contracts from the
JPA entity, and the `exception` package centralizes error handling per
Principle V (Observability).

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| No authentication (Principle IV) | Spec explicitly defines this as a single-user/internal API without auth requirements | Adding Spring Security would increase scope without delivering value for the stated use case. Auth can be added in a future iteration without architectural changes. |
