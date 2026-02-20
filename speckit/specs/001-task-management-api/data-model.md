# Data Model: API REST Gestión de Tareas

**Feature Branch**: `001-task-management-api`
**Date**: 2026-02-18

## Entities

### Task

Represents a unit of work to be tracked by the user.

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| id | Long | Primary key, auto-generated, sequential | Unique identifier assigned by the system |
| title | String | NOT NULL, NOT BLANK, max 255 chars | Mandatory title describing the task |
| description | String | Nullable, max 1000 chars | Optional detailed description |
| completed | Boolean | NOT NULL, default: false | Whether the task has been completed |
| createdAt | Timestamp | NOT NULL, set at creation, immutable | When the task was created |

### Field Details

**id**
- Auto-incremented by the database (sequential numeric).
- Exposed in all API responses.
- Used as the path parameter for single-task operations.

**title**
- Required on creation. Blank or whitespace-only values are rejected.
- Maximum length: 255 characters.
- Immutable after creation (no edit endpoint).

**description**
- Optional on creation. Defaults to null if not provided.
- Maximum length: 1000 characters.
- Immutable after creation.

**completed**
- Defaults to `false` when a task is created.
- Transitions to `true` via the completion endpoint.
- Transition is one-way: once completed, cannot be reverted.
- The completion operation is idempotent.

**createdAt**
- Set automatically at the moment of task creation.
- Never modified after initial assignment.
- Returned in ISO 8601 format in API responses.

## State Transitions

```text
                  ┌─────────────────────┐
                  │                     │
    CREATE ──►  [ NOT COMPLETED ]       │
                  │                     │
                  │   COMPLETE           │
                  │   (idempotent)      │
                  ▼                     │
              [ COMPLETED ] ◄───────────┘
                  │          (repeat COMPLETE
                  │           = no change)
                  │
                DELETE
                  │
                  ▼
              [ DELETED ]
                (removed from system)
```

**Valid transitions**:
- NOT COMPLETED → COMPLETED (via completion endpoint)
- COMPLETED → COMPLETED (idempotent, no state change)
- NOT COMPLETED → DELETED (via delete endpoint)
- COMPLETED → DELETED (via delete endpoint)

**Invalid transitions**:
- COMPLETED → NOT COMPLETED (no "uncomplete" operation)
- DELETED → any state (task is permanently removed)

## Database Schema

```sql
-- V1__create_tasks_table.sql (Flyway migration)
CREATE TABLE tasks (
    id          BIGSERIAL       PRIMARY KEY,
    title       VARCHAR(255)    NOT NULL,
    description VARCHAR(1000),
    completed   BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

## Validation Rules Summary

| Field | Rule | Error when violated |
|-------|------|---------------------|
| title | Must not be null | "Title is required" |
| title | Must not be blank (whitespace-only) | "Title must not be blank" |
| title | Must not exceed 255 characters | "Title must not exceed 255 characters" |
| description | Must not exceed 1000 characters | "Description must not exceed 1000 characters" |
| id (path param) | Must be a valid positive number | "Invalid task ID format" |
| id (path param) | Must reference an existing task | "Task not found with id: {id}" |

## API Data Transfer Objects

### CreateTaskRequest (input)

| Field | Type | Required | Constraints |
|-------|------|----------|-------------|
| title | String | Yes | Not blank, max 255 chars |
| description | String | No | Max 1000 chars |

### TaskResponse (output)

| Field | Type | Always present | Description |
|-------|------|----------------|-------------|
| id | Long | Yes | Task identifier |
| title | String | Yes | Task title |
| description | String | Yes (nullable) | Task description or null |
| completed | Boolean | Yes | Completion status |
| createdAt | String (ISO 8601) | Yes | Creation timestamp |

### ErrorResponse (output)

| Field | Type | Always present | Description |
|-------|------|----------------|-------------|
| errorCode | String | Yes | Machine-readable error code (e.g., "TASK_NOT_FOUND") |
| message | String | Yes | Human-readable error description |
| correlationId | String | Yes | Request correlation ID for tracing |
