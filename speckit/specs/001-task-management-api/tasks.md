# Tasks: API REST Gestión de Tareas

**Input**: Design documents from `/specs/001-task-management-api/`
**Prerequisites**: plan.md (required), spec.md (required), research.md, data-model.md, contracts/openapi.yaml

**Tests**: Included per Constitution Principle III (Test-First, NON-NEGOTIABLE). TDD cycle enforced: tests written and failing before implementation.

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

## Path Conventions

- **Single project**: Standard Maven layout at repository root
- Base package: `src/main/java/com/example/taskapi/`
- Test package: `src/test/java/com/example/taskapi/`
- Resources: `src/main/resources/`

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Project initialization with Maven and Spring Boot 3.x

- [x] T001 Initialize Maven project with Spring Boot 3.x parent POM and all dependencies (spring-boot-starter-web, spring-boot-starter-data-jpa, spring-boot-starter-validation, spring-boot-starter-actuator, flyway-core, postgresql, h2, logstash-logback-encoder, spring-boot-starter-test) in pom.xml
- [x] T002 Create package directory structure and Spring Boot main class in src/main/java/com/example/taskapi/TaskApiApplication.java with sub-packages: controller/, dto/, exception/, filter/, model/, repository/, service/
- [x] T003 [P] Create application configuration files: src/main/resources/application.yml (PostgreSQL, Flyway, Actuator, server port 8080) and src/main/resources/application-test.yml (H2 in PostgreSQL mode)

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core infrastructure that MUST be complete before ANY user story can be implemented

**CRITICAL**: No user story work can begin until this phase is complete

- [x] T004 Create Flyway migration src/main/resources/db/migration/V1__create_tasks_table.sql with schema: id BIGSERIAL PK, title VARCHAR(255) NOT NULL, description VARCHAR(1000), completed BOOLEAN NOT NULL DEFAULT FALSE, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
- [x] T005 Create Task JPA entity in src/main/java/com/example/taskapi/model/Task.java with fields: id (Long, auto-generated), title (String, not null), description (String, nullable), completed (boolean, default false), createdAt (LocalDateTime, set on persist). Map to "tasks" table with column name "created_at"
- [x] T006 Create TaskRepository interface extending JpaRepository<Task, Long> in src/main/java/com/example/taskapi/repository/TaskRepository.java
- [x] T007 [P] Create CreateTaskRequest DTO in src/main/java/com/example/taskapi/dto/CreateTaskRequest.java with fields: title (@NotBlank, @Size max 255), description (@Size max 1000, nullable). Configure Jackson to ignore unknown properties
- [x] T008 [P] Create TaskResponse DTO in src/main/java/com/example/taskapi/dto/TaskResponse.java with fields: id (Long), title (String), description (String nullable), completed (boolean), createdAt (String, ISO 8601 format). Include static factory method fromEntity(Task)
- [x] T009 [P] Create ErrorResponse DTO in src/main/java/com/example/taskapi/dto/ErrorResponse.java with fields: errorCode (String), message (String), correlationId (String)
- [x] T010 [P] Create TaskNotFoundException in src/main/java/com/example/taskapi/exception/TaskNotFoundException.java extending RuntimeException, accepting task ID in constructor with message "Task not found with id: {id}"
- [x] T011 Create GlobalExceptionHandler in src/main/java/com/example/taskapi/exception/GlobalExceptionHandler.java using @RestControllerAdvice. Handle: TaskNotFoundException → 404 with TASK_NOT_FOUND, MethodArgumentNotValidException → 400 with VALIDATION_ERROR, MethodArgumentTypeMismatchException → 400 with INVALID_PARAMETER. Include correlationId from MDC in all error responses
- [x] T012 Create CorrelationIdFilter in src/main/java/com/example/taskapi/filter/CorrelationIdFilter.java as a servlet filter that reads X-Correlation-Id header (or generates UUID), sets it in MDC as "correlationId", and adds it to response header
- [x] T013 Create TaskService interface in src/main/java/com/example/taskapi/service/TaskService.java with method signatures: Task createTask(CreateTaskRequest), List<Task> getAllTasks(), Task getTaskById(Long), Task completeTask(Long), void deleteTask(Long)
- [x] T014 [P] Configure Logback JSON structured logging in src/main/resources/logback-spring.xml with logstash-logback-encoder for non-local profiles and plain-text console appender for local development. Include correlationId from MDC in JSON output

**Checkpoint**: Foundation ready — entity, repository, DTOs, exception handling, correlation ID filter, logging, and service interface are in place. User story implementation can now begin.

---

## Phase 3: User Story 1 — Crear y listar tareas (Priority: P1) MVP

**Goal**: Users can create tasks with a mandatory title and optional description, and list all existing tasks.

**Independent Test**: Create a task via POST, verify it appears in GET list response. Create task without title and verify 400 error. Request empty list and verify empty array.

### Tests for User Story 1 (TDD: write FIRST, verify FAIL)

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [x] T015 [P] [US1] Write unit tests for createTask() and getAllTasks() in src/test/java/com/example/taskapi/service/TaskServiceTest.java. Test cases: create with valid title+description returns saved task, create with valid title only (null description) returns saved task, getAllTasks returns list of tasks, getAllTasks on empty repository returns empty list. Mock TaskRepository
- [x] T016 [P] [US1] Write integration tests for POST /api/v1/tasks and GET /api/v1/tasks in src/test/java/com/example/taskapi/controller/TaskControllerIntegrationTest.java using @SpringBootTest + MockMvc + H2. Test cases: POST with title+description → 201 with task body, POST with title only → 201 with null description, POST without title → 400 VALIDATION_ERROR, POST with blank title → 400 VALIDATION_ERROR, POST with title > 255 chars → 400 VALIDATION_ERROR, GET list with tasks → 200 with array, GET list empty → 200 with empty array, POST with unknown fields → 201 (fields ignored)

### Implementation for User Story 1

- [x] T017 [US1] Implement createTask() and getAllTasks() in src/main/java/com/example/taskapi/service/TaskServiceImpl.java. createTask: map DTO to entity, save via repository, return saved entity. getAllTasks: return repository.findAll()
- [x] T018 [US1] Implement POST /api/v1/tasks and GET /api/v1/tasks endpoints in src/main/java/com/example/taskapi/controller/TaskController.java. POST: accept @Valid CreateTaskRequest, call service.createTask(), return 201 with TaskResponse. GET: call service.getAllTasks(), return 200 with List<TaskResponse>
- [x] T019 [US1] Run all US1 tests (mvn test -Dtest="TaskServiceTest#*create*,TaskServiceTest#*getAll*,TaskControllerIntegrationTest#*create*,TaskControllerIntegrationTest#*list*") and verify they pass

**Checkpoint**: User Story 1 is fully functional. Users can create and list tasks. POST validates input and returns clear errors.

---

## Phase 4: User Story 2 — Consultar y completar tareas (Priority: P2)

**Goal**: Users can retrieve a specific task by ID and mark it as completed (idempotent operation).

**Independent Test**: Create a task, GET by ID and verify details. Mark as completed via PATCH and verify completed=true. PATCH again and verify same response (idempotent). GET non-existent ID and verify 404.

### Tests for User Story 2 (TDD: write FIRST, verify FAIL)

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [x] T020 [P] [US2] Write unit tests for getTaskById() and completeTask() in src/test/java/com/example/taskapi/service/TaskServiceTest.java. Test cases: getTaskById with existing ID returns task, getTaskById with non-existent ID throws TaskNotFoundException, completeTask on incomplete task sets completed=true and saves, completeTask on already-completed task returns task unchanged (idempotent), completeTask with non-existent ID throws TaskNotFoundException. Mock TaskRepository
- [x] T021 [P] [US2] Write integration tests for GET /api/v1/tasks/{id} and PATCH /api/v1/tasks/{id}/complete in src/test/java/com/example/taskapi/controller/TaskControllerIntegrationTest.java. Test cases: GET existing task → 200 with task body, GET non-existent ID → 404 TASK_NOT_FOUND, GET invalid ID format (e.g. "abc") → 400 INVALID_PARAMETER, PATCH complete incomplete task → 200 with completed=true, PATCH complete already-completed task → 200 with completed=true (idempotent), PATCH complete non-existent ID → 404 TASK_NOT_FOUND

### Implementation for User Story 2

- [x] T022 [US2] Implement getTaskById() and completeTask() in src/main/java/com/example/taskapi/service/TaskServiceImpl.java. getTaskById: findById or throw TaskNotFoundException. completeTask: find task, if not completed set completed=true and save, return task
- [x] T023 [US2] Implement GET /api/v1/tasks/{id} and PATCH /api/v1/tasks/{id}/complete endpoints in src/main/java/com/example/taskapi/controller/TaskController.java. GET: call service.getTaskById(), return 200 with TaskResponse. PATCH: call service.completeTask(), return 200 with TaskResponse
- [x] T024 [US2] Run all US2 tests (mvn test -Dtest="TaskServiceTest#*getTaskById*,TaskServiceTest#*complete*,TaskControllerIntegrationTest#*getTask*,TaskControllerIntegrationTest#*complete*") and verify they pass

**Checkpoint**: User Stories 1 AND 2 are both functional. Users can create, list, view by ID, and complete tasks.

---

## Phase 5: User Story 3 — Eliminar tareas (Priority: P3)

**Goal**: Users can permanently delete tasks they no longer need.

**Independent Test**: Create a task, DELETE by ID and verify 204. GET deleted task and verify 404. DELETE non-existent ID and verify 404.

### Tests for User Story 3 (TDD: write FIRST, verify FAIL)

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [x] T025 [P] [US3] Write unit tests for deleteTask() in src/test/java/com/example/taskapi/service/TaskServiceTest.java. Test cases: deleteTask with existing ID calls repository.delete(), deleteTask with non-existent ID throws TaskNotFoundException. Mock TaskRepository
- [x] T026 [P] [US3] Write integration tests for DELETE /api/v1/tasks/{id} in src/test/java/com/example/taskapi/controller/TaskControllerIntegrationTest.java. Test cases: DELETE existing task → 204 no content, DELETE then GET same ID → 404, DELETE non-existent ID → 404 TASK_NOT_FOUND, DELETE invalid ID format → 400 INVALID_PARAMETER

### Implementation for User Story 3

- [x] T027 [US3] Implement deleteTask() in src/main/java/com/example/taskapi/service/TaskServiceImpl.java. Find task by ID or throw TaskNotFoundException, then call repository.delete()
- [x] T028 [US3] Implement DELETE /api/v1/tasks/{id} endpoint in src/main/java/com/example/taskapi/controller/TaskController.java. Call service.deleteTask(), return 204 no content
- [x] T029 [US3] Run all US3 tests (mvn test -Dtest="TaskServiceTest#*delete*,TaskControllerIntegrationTest#*delete*") and verify they pass

**Checkpoint**: All three user stories are independently functional. Full CRUD + complete lifecycle works.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Contract validation, containerization, and final verification

- [x] T030 [P] Write contract tests in src/test/java/com/example/taskapi/contract/TaskApiContractTest.java to verify all endpoints match the OpenAPI spec in specs/001-task-management-api/contracts/openapi.yaml (response schemas, status codes, content types)
- [x] T031 [P] Create Dockerfile at repository root for production deployment (multi-stage build: Maven build stage + Java 17 runtime stage, expose port 8080)
- [x] T032 Run full test suite (mvn test) and verify all unit, integration, and contract tests pass
- [x] T033 Run quickstart.md validation: start application with H2 profile and execute all curl commands from specs/001-task-management-api/quickstart.md to verify expected responses

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — can start immediately
- **Foundational (Phase 2)**: Depends on Setup completion — BLOCKS all user stories
- **User Stories (Phase 3-5)**: All depend on Foundational phase completion
  - User stories can proceed in parallel (if staffed)
  - Or sequentially in priority order (P1 → P2 → P3)
- **Polish (Phase 6)**: Depends on all user stories being complete

### User Story Dependencies

- **User Story 1 (P1)**: Can start after Foundational (Phase 2) — No dependencies on other stories
- **User Story 2 (P2)**: Can start after Foundational (Phase 2) — No dependencies on US1 (uses same entity/repository but different service methods)
- **User Story 3 (P3)**: Can start after Foundational (Phase 2) — No dependencies on US1/US2

### Within Each User Story

- Tests MUST be written and FAIL before implementation (Constitution Principle III)
- Unit tests and integration tests can be written in parallel [P]
- Service implementation before controller implementation
- Verify all story tests pass before moving to next priority

### Parallel Opportunities

- Phase 1: T003 can run in parallel with T001+T002 (after project init)
- Phase 2: T007, T008, T009, T010 can all run in parallel (independent DTOs/exceptions). T014 can run in parallel with all
- Phase 3 (US1): T015 and T016 in parallel (unit tests + integration tests, different files)
- Phase 4 (US2): T020 and T021 in parallel
- Phase 5 (US3): T025 and T026 in parallel
- Phase 6: T030 and T031 in parallel
- Cross-story: US1, US2, US3 can run in parallel if multiple developers available

---

## Parallel Example: User Story 1

```bash
# Launch both test files in parallel (TDD: write tests first):
Task: "Write unit tests for createTask() and getAllTasks() in src/test/java/com/example/taskapi/service/TaskServiceTest.java"
Task: "Write integration tests for POST and GET /api/v1/tasks in src/test/java/com/example/taskapi/controller/TaskControllerIntegrationTest.java"

# Then implement sequentially (service before controller):
Task: "Implement createTask() and getAllTasks() in TaskServiceImpl.java"
Task: "Implement POST and GET endpoints in TaskController.java"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational (CRITICAL — blocks all stories)
3. Complete Phase 3: User Story 1 (create + list tasks)
4. **STOP and VALIDATE**: Test User Story 1 independently
5. Deploy/demo if ready

### Incremental Delivery

1. Complete Setup + Foundational → Foundation ready
2. Add User Story 1 → Test independently → Deploy/Demo (MVP!)
3. Add User Story 2 → Test independently → Deploy/Demo
4. Add User Story 3 → Test independently → Deploy/Demo
5. Polish phase → Final validation → Production-ready

### Parallel Team Strategy

With multiple developers:

1. Team completes Setup + Foundational together
2. Once Foundational is done:
   - Developer A: User Story 1 (create + list)
   - Developer B: User Story 2 (get by ID + complete)
   - Developer C: User Story 3 (delete)
3. Stories complete and integrate independently
4. Team converges on Polish phase

---

## Notes

- [P] tasks = different files, no dependencies
- [Story] label maps task to specific user story for traceability
- Each user story is independently completable and testable
- TDD enforced: tests MUST fail before implementation begins (Constitution Principle III)
- Commit after each task or logical group using conventional commits
- Stop at any checkpoint to validate story independently
