# Feature Specification: API REST Gestión de Tareas

**Feature Branch**: `001-task-management-api`
**Created**: 2026-02-18
**Status**: Draft
**Input**: User description: "API REST para gestión de tareas. Los usuarios pueden crear tareas con título obligatorio y descripción opcional, listar todas las tareas, obtener una tarea específica por ID, marcar una tarea como completada (operación idempotente), y eliminar tareas. El sistema debe manejar errores correctamente retornando mensajes claros cuando una tarea no existe o cuando los datos de entrada son inválidos."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Crear y listar tareas (Priority: P1)

Un usuario crea nuevas tareas proporcionando un título obligatorio y una descripción opcional. El sistema persiste la tarea y le asigna un identificador único. El usuario puede listar todas las tareas existentes para ver el estado general de su trabajo.

**Why this priority**: Sin la capacidad de crear y ver tareas, ninguna otra funcionalidad tiene sentido. Este es el flujo mínimo viable que entrega valor inmediato.

**Independent Test**: Se puede probar creando una tarea y verificando que aparece en el listado. Entrega valor como registro básico de tareas pendientes.

**Acceptance Scenarios**:

1. **Given** el sistema no tiene tareas, **When** el usuario crea una tarea con título "Comprar leche", **Then** el sistema la persiste y retorna la tarea creada con un identificador único, título, descripción vacía, estado no completada, y fecha de creación.
2. **Given** el sistema no tiene tareas, **When** el usuario crea una tarea con título "Estudiar" y descripción "Preparar examen de matemáticas", **Then** el sistema la persiste y retorna la tarea con ambos campos correctamente almacenados.
3. **Given** existen 3 tareas en el sistema, **When** el usuario solicita el listado de tareas, **Then** el sistema retorna las 3 tareas con todos sus atributos.
4. **Given** el sistema no tiene tareas, **When** el usuario solicita el listado, **Then** el sistema retorna una colección vacía.
5. **Given** el usuario intenta crear una tarea sin título, **When** envía la solicitud, **Then** el sistema rechaza la petición e indica claramente que el título es obligatorio.
6. **Given** el usuario intenta crear una tarea con un título vacío (solo espacios en blanco), **When** envía la solicitud, **Then** el sistema rechaza la petición e indica que el título no puede estar vacío.

---

### User Story 2 - Consultar y completar tareas (Priority: P2)

Un usuario consulta los detalles de una tarea específica por su identificador. También puede marcar una tarea como completada. La operación de completar es idempotente: marcar como completada una tarea que ya está completada no produce error ni cambia su estado.

**Why this priority**: Ver el detalle y cambiar el estado de una tarea es el siguiente paso natural tras crearlas. Permite gestionar el ciclo de vida de las tareas.

**Independent Test**: Se puede probar obteniendo una tarea existente por ID y marcándola como completada, verificando que el estado cambia y que repetir la operación no genera errores.

**Acceptance Scenarios**:

1. **Given** existe una tarea con identificador 5, **When** el usuario solicita la tarea con ID 5, **Then** el sistema retorna todos los detalles de esa tarea.
2. **Given** no existe una tarea con identificador 999, **When** el usuario solicita la tarea con ID 999, **Then** el sistema responde con un error claro indicando que la tarea no fue encontrada.
3. **Given** existe una tarea no completada con ID 5, **When** el usuario marca la tarea como completada, **Then** el sistema actualiza el estado a completada y retorna la tarea actualizada.
4. **Given** existe una tarea ya completada con ID 5, **When** el usuario vuelve a marcar la tarea como completada, **Then** el sistema responde exitosamente sin cambiar el estado (idempotencia) y retorna la tarea sin modificaciones.
5. **Given** no existe una tarea con ID 999, **When** el usuario intenta marcar la tarea 999 como completada, **Then** el sistema responde con un error indicando que la tarea no fue encontrada.

---

### User Story 3 - Eliminar tareas (Priority: P3)

Un usuario elimina tareas que ya no necesita. El sistema remueve permanentemente la tarea y confirma la eliminación.

**Why this priority**: La eliminación es funcionalidad complementaria. Las tareas pueden crearse, verse y completarse sin necesidad de eliminarlas. Es la última pieza del ciclo de vida.

**Independent Test**: Se puede probar creando una tarea, eliminándola, y verificando que ya no aparece en el listado ni puede consultarse por ID.

**Acceptance Scenarios**:

1. **Given** existe una tarea con ID 5, **When** el usuario elimina la tarea con ID 5, **Then** el sistema confirma la eliminación exitosa.
2. **Given** se eliminó la tarea con ID 5, **When** el usuario intenta consultar la tarea con ID 5, **Then** el sistema indica que la tarea no fue encontrada.
3. **Given** no existe una tarea con ID 999, **When** el usuario intenta eliminar la tarea con ID 999, **Then** el sistema responde con un error indicando que la tarea no fue encontrada.

---

### Edge Cases

- What happens when the user sends a request body with extra/unknown fields? The system MUST ignore unknown fields and process only the recognized ones.
- What happens when the title exceeds a reasonable length (e.g., 255 characters)? The system MUST reject titles that exceed the maximum allowed length with a clear error message.
- What happens when the description is extremely long? The system MUST enforce a maximum length and reject requests that exceed it.
- How does the system handle concurrent requests to complete the same task? The idempotent nature of the operation ensures consistent behavior regardless of ordering.
- What happens when the user provides a non-numeric or malformed task ID? The system MUST return a clear error indicating the ID format is invalid.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST allow users to create a task by providing a title (mandatory, non-blank, max 255 characters) and an optional description (max 1000 characters).
- **FR-002**: System MUST assign a unique identifier and a creation timestamp to each new task automatically.
- **FR-003**: System MUST set new tasks to a "not completed" state by default.
- **FR-004**: System MUST allow users to retrieve a list of all existing tasks, returning an empty collection when no tasks exist.
- **FR-005**: System MUST allow users to retrieve a single task by its unique identifier.
- **FR-006**: System MUST allow users to mark a task as completed. This operation MUST be idempotent: completing an already-completed task succeeds without error and without modifying the task.
- **FR-007**: System MUST allow users to permanently delete a task by its unique identifier.
- **FR-008**: System MUST return a clear, descriptive error message when a requested task does not exist.
- **FR-009**: System MUST validate all input data and return specific, actionable error messages when validation fails (e.g., missing title, blank title, title too long).
- **FR-010**: System MUST ignore unrecognized fields in request data and process only known fields.
- **FR-011**: System MUST return a clear error when the task identifier format is invalid.

### Key Entities

- **Task**: Represents a unit of work to be tracked. Key attributes: unique identifier, title (mandatory, max 255 characters), description (optional, max 1000 characters), completion status (boolean, defaults to not completed), creation timestamp (set automatically at creation).

## Assumptions

- The API does not require authentication or authorization. It is assumed to be a single-user or internal-use system.
- Task listing returns all tasks without pagination. Pagination may be added in a future iteration if the volume of tasks warrants it.
- Tasks cannot be edited after creation (only completed or deleted). Update/edit functionality is out of scope.
- The "completed" state is final and irreversible through this API. There is no "uncomplete" or "reopen" operation.
- Task identifiers are sequential numeric values assigned by the system.
- All communication uses JSON format for requests and responses.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Users can create a new task in under 2 seconds from submitting the request to receiving confirmation.
- **SC-002**: Users can retrieve the full task list in under 2 seconds for up to 1000 tasks.
- **SC-003**: 100% of invalid requests (missing title, non-existent task, malformed ID) receive a descriptive error message that identifies the specific problem.
- **SC-004**: Marking an already-completed task as completed produces the same successful response as the first completion, with no side effects.
- **SC-005**: After deleting a task, the task is no longer retrievable via any operation (list or individual lookup).
- **SC-006**: The system correctly handles all five CRUD operations (create, read one, read all, complete, delete) without data loss or corruption.
