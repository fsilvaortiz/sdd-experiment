# Quickstart: API REST Gestión de Tareas

**Feature Branch**: `001-task-management-api`
**Date**: 2026-02-18

## Prerequisites

- Java 17+ installed (`java -version`)
- Maven 3.8+ installed (`mvn -version`)
- PostgreSQL running (or use the H2 profile for quick testing)

## Build and Run

```bash
# Clone and switch to the feature branch
git checkout 001-task-management-api

# Build the project
mvn clean package

# Run with H2 (no PostgreSQL needed)
mvn spring-boot:run -Dspring-boot.run.profiles=test

# Run with PostgreSQL (configure connection in application.yml first)
mvn spring-boot:run
```

The API starts at `http://localhost:8080`.

## Verify It Works

### Health check

```bash
curl http://localhost:8080/actuator/health
```

Expected: `{"status":"UP"}`

### Create a task

```bash
curl -X POST http://localhost:8080/api/v1/tasks \
  -H "Content-Type: application/json" \
  -d '{"title": "Comprar leche", "description": "En el supermercado"}'
```

Expected: `201 Created` with the task object including `id`, `title`,
`description`, `completed: false`, and `createdAt`.

### List all tasks

```bash
curl http://localhost:8080/api/v1/tasks
```

Expected: `200 OK` with an array of tasks.

### Get a task by ID

```bash
curl http://localhost:8080/api/v1/tasks/1
```

Expected: `200 OK` with the task details.

### Mark a task as completed

```bash
curl -X PATCH http://localhost:8080/api/v1/tasks/1/complete
```

Expected: `200 OK` with `completed: true`. Running the same command
again returns the same result (idempotent).

### Delete a task

```bash
curl -X DELETE http://localhost:8080/api/v1/tasks/1
```

Expected: `204 No Content`.

## Error Scenarios

### Task not found

```bash
curl http://localhost:8080/api/v1/tasks/999
```

Expected: `404` with error body:
```json
{
  "errorCode": "TASK_NOT_FOUND",
  "message": "Task not found with id: 999",
  "correlationId": "..."
}
```

### Validation error (missing title)

```bash
curl -X POST http://localhost:8080/api/v1/tasks \
  -H "Content-Type: application/json" \
  -d '{"description": "Sin título"}'
```

Expected: `400` with error body:
```json
{
  "errorCode": "VALIDATION_ERROR",
  "message": "Title must not be blank",
  "correlationId": "..."
}
```

## Run Tests

```bash
# All tests
mvn test

# Only unit tests
mvn test -Dtest="*Test"

# Only integration tests
mvn test -Dtest="*IntegrationTest"
```

## Configuration

### application.yml (PostgreSQL)

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/taskdb
    username: taskuser
    password: taskpass
  jpa:
    hibernate:
      ddl-auto: validate
  flyway:
    enabled: true

server:
  port: 8080
```

### application-test.yml (H2)

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb;MODE=PostgreSQL
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: none
  flyway:
    enabled: true
```
