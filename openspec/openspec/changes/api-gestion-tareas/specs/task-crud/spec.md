## ADDED Requirements

### Requirement: Crear tarea
El sistema SHALL permitir crear una tarea mediante `POST /api/tareas` con un body JSON que contenga `titulo` (obligatorio) y `descripcion` (opcional). El sistema MUST retornar la tarea creada con su `id` auto-generado, `completada` en `false`, y `fechaCreacion` asignada automáticamente. El código de respuesta MUST ser `201 Created`.

#### Scenario: Crear tarea con título y descripción
- **WHEN** se envía `POST /api/tareas` con body `{"titulo": "Comprar leche", "descripcion": "En el supermercado"}`
- **THEN** el sistema retorna `201 Created` con la tarea creada incluyendo `id`, `titulo`, `descripcion`, `completada: false` y `fechaCreacion`

#### Scenario: Crear tarea solo con título
- **WHEN** se envía `POST /api/tareas` con body `{"titulo": "Comprar leche"}`
- **THEN** el sistema retorna `201 Created` con la tarea creada donde `descripcion` es `null`

#### Scenario: Crear tarea sin título
- **WHEN** se envía `POST /api/tareas` con body `{"descripcion": "Sin título"}`
- **THEN** el sistema retorna `400 Bad Request` con mensaje de error indicando que el título es obligatorio

#### Scenario: Crear tarea con título vacío
- **WHEN** se envía `POST /api/tareas` con body `{"titulo": ""}`
- **THEN** el sistema retorna `400 Bad Request` con mensaje de error indicando que el título no puede estar vacío

### Requirement: Listar tareas
El sistema SHALL permitir obtener todas las tareas mediante `GET /api/tareas`. El código de respuesta MUST ser `200 OK` y el body MUST ser un array JSON de tareas.

#### Scenario: Listar tareas existentes
- **WHEN** existen tareas en el sistema y se envía `GET /api/tareas`
- **THEN** el sistema retorna `200 OK` con un array JSON conteniendo todas las tareas

#### Scenario: Listar tareas sin datos
- **WHEN** no existen tareas en el sistema y se envía `GET /api/tareas`
- **THEN** el sistema retorna `200 OK` con un array JSON vacío `[]`

### Requirement: Obtener tarea por ID
El sistema SHALL permitir obtener una tarea específica mediante `GET /api/tareas/{id}`. El código de respuesta MUST ser `200 OK` con la tarea solicitada.

#### Scenario: Obtener tarea existente
- **WHEN** existe una tarea con ID 1 y se envía `GET /api/tareas/1`
- **THEN** el sistema retorna `200 OK` con los datos completos de la tarea

#### Scenario: Obtener tarea inexistente
- **WHEN** no existe una tarea con ID 99 y se envía `GET /api/tareas/99`
- **THEN** el sistema retorna `404 Not Found` con mensaje de error

### Requirement: Eliminar tarea
El sistema SHALL permitir eliminar una tarea mediante `DELETE /api/tareas/{id}`. El código de respuesta MUST ser `204 No Content` sin body de respuesta.

#### Scenario: Eliminar tarea existente
- **WHEN** existe una tarea con ID 1 y se envía `DELETE /api/tareas/1`
- **THEN** el sistema retorna `204 No Content` y la tarea deja de existir en el sistema

#### Scenario: Eliminar tarea inexistente
- **WHEN** no existe una tarea con ID 99 y se envía `DELETE /api/tareas/99`
- **THEN** el sistema retorna `404 Not Found` con mensaje de error
