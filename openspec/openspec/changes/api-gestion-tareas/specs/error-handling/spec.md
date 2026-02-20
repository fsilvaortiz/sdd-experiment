## ADDED Requirements

### Requirement: Formato uniforme de errores
El sistema SHALL retornar todos los errores en un formato JSON consistente con los campos `status` (código HTTP numérico), `error` (nombre del error HTTP) y `message` (descripción legible del error).

#### Scenario: Formato de error 404
- **WHEN** se solicita un recurso que no existe
- **THEN** el sistema retorna un body JSON con `{"status": 404, "error": "Not Found", "message": "<descripción del recurso no encontrado>"}`

#### Scenario: Formato de error 400
- **WHEN** se envía una petición con datos inválidos
- **THEN** el sistema retorna un body JSON con `{"status": 400, "error": "Bad Request", "message": "<descripción del error de validación>"}`

### Requirement: Manejo de recurso no encontrado
El sistema SHALL retornar `404 Not Found` cuando se intente acceder, modificar o eliminar una tarea que no existe. El mensaje MUST incluir el ID de la tarea solicitada.

#### Scenario: GET a tarea inexistente
- **WHEN** se envía `GET /api/tareas/{id}` con un ID que no existe
- **THEN** el sistema retorna `404 Not Found` con mensaje que incluye el ID solicitado

#### Scenario: DELETE a tarea inexistente
- **WHEN** se envía `DELETE /api/tareas/{id}` con un ID que no existe
- **THEN** el sistema retorna `404 Not Found` con mensaje que incluye el ID solicitado

#### Scenario: PATCH completar tarea inexistente
- **WHEN** se envía `PATCH /api/tareas/{id}/completar` con un ID que no existe
- **THEN** el sistema retorna `404 Not Found` con mensaje que incluye el ID solicitado

### Requirement: Manejo de validación de datos
El sistema SHALL retornar `400 Bad Request` cuando los datos de entrada no cumplan las validaciones requeridas. El mensaje MUST describir qué campo falló la validación.

#### Scenario: Título ausente en creación
- **WHEN** se envía `POST /api/tareas` sin el campo `titulo`
- **THEN** el sistema retorna `400 Bad Request` con mensaje indicando que el título es obligatorio

#### Scenario: Título vacío en creación
- **WHEN** se envía `POST /api/tareas` con `titulo` vacío o solo espacios
- **THEN** el sistema retorna `400 Bad Request` con mensaje indicando que el título no puede estar vacío
