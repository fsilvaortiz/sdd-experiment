# Requirements Document

## Introduction

Esta especificación define los requisitos para una API REST de gestión de tareas construida con Java Spring Boot. La API permitirá a los usuarios crear, listar, completar y eliminar tareas a través de endpoints HTTP estándar.

## Glossary

- **Task_API**: El sistema API REST que gestiona operaciones sobre tareas
- **Task**: Una entidad que representa una tarea con identificador único, descripción, estado de completado y fecha de creación
- **Client**: La aplicación o usuario que consume los endpoints de la API
- **Task_Repository**: El componente que persiste y recupera tareas del almacenamiento

## Requirements

### Requirement 1: Crear Tareas

**User Story:** Como cliente de la API, quiero crear nuevas tareas con una descripción, para poder registrar trabajo pendiente.

#### Acceptance Criteria

1. WHEN THE Client envía una solicitud POST con una descripción válida, THE Task_API SHALL crear una nueva Task con estado no completado
2. WHEN THE Client envía una solicitud POST con una descripción válida, THE Task_API SHALL asignar un identificador único a la Task
3. WHEN THE Client envía una solicitud POST con una descripción válida, THE Task_API SHALL registrar la fecha y hora de creación
4. WHEN THE Client envía una solicitud POST con una descripción válida, THE Task_API SHALL retornar la Task creada con código HTTP 201
5. IF THE Client envía una solicitud POST sin descripción, THEN THE Task_API SHALL retornar un error con código HTTP 400
6. IF THE Client envía una solicitud POST con descripción vacía, THEN THE Task_API SHALL retornar un error con código HTTP 400

### Requirement 2: Listar Tareas

**User Story:** Como cliente de la API, quiero obtener la lista de todas las tareas, para poder visualizar el trabajo pendiente y completado.

#### Acceptance Criteria

1. WHEN THE Client envía una solicitud GET al endpoint de tareas, THE Task_API SHALL retornar todas las Task existentes con código HTTP 200
2. WHEN THE Client envía una solicitud GET al endpoint de tareas, THE Task_API SHALL incluir el identificador, descripción, estado y fecha de creación de cada Task
3. WHEN no existen Task en el sistema, THE Task_API SHALL retornar una lista vacía con código HTTP 200

### Requirement 3: Completar Tareas

**User Story:** Como cliente de la API, quiero marcar tareas como completadas, para poder indicar que el trabajo ha sido finalizado.

#### Acceptance Criteria

1. WHEN THE Client envía una solicitud PUT o PATCH con un identificador válido de Task, THE Task_API SHALL actualizar el estado de la Task a completado
2. WHEN THE Client envía una solicitud PUT o PATCH con un identificador válido de Task, THE Task_API SHALL retornar la Task actualizada con código HTTP 200
3. IF THE Client envía una solicitud PUT o PATCH con un identificador que no existe, THEN THE Task_API SHALL retornar un error con código HTTP 404
4. WHILE una Task tiene estado completado, THE Task_API SHALL mantener ese estado en respuestas subsecuentes

### Requirement 4: Eliminar Tareas

**User Story:** Como cliente de la API, quiero eliminar tareas, para poder remover trabajo que ya no es relevante.

#### Acceptance Criteria

1. WHEN THE Client envía una solicitud DELETE con un identificador válido de Task, THE Task_API SHALL eliminar la Task del Task_Repository
2. WHEN THE Client envía una solicitud DELETE con un identificador válido de Task, THE Task_API SHALL retornar código HTTP 204
3. IF THE Client envía una solicitud DELETE con un identificador que no existe, THEN THE Task_API SHALL retornar un error con código HTTP 404
4. WHEN una Task ha sido eliminada, THE Task_API SHALL excluir esa Task de respuestas subsecuentes al listar tareas

### Requirement 5: Validación y Manejo de Errores

**User Story:** Como cliente de la API, quiero recibir mensajes de error claros, para poder corregir solicitudes inválidas.

#### Acceptance Criteria

1. WHEN THE Task_API retorna un error, THE Task_API SHALL incluir un mensaje descriptivo del problema
2. WHEN THE Task_API retorna un error, THE Task_API SHALL incluir el código de estado HTTP apropiado
3. IF THE Client envía una solicitud con formato JSON inválido, THEN THE Task_API SHALL retornar un error con código HTTP 400
4. IF ocurre un error interno del servidor, THEN THE Task_API SHALL retornar código HTTP 500 sin exponer detalles de implementación

### Requirement 6: Persistencia de Datos

**User Story:** Como cliente de la API, quiero que las tareas persistan entre reinicios, para no perder información.

#### Acceptance Criteria

1. WHEN una Task es creada, THE Task_Repository SHALL persistir la Task en almacenamiento duradero
2. WHEN una Task es actualizada, THE Task_Repository SHALL persistir los cambios en almacenamiento duradero
3. WHEN una Task es eliminada, THE Task_Repository SHALL remover la Task del almacenamiento duradero
4. WHEN THE Task_API se reinicia, THE Task_API SHALL recuperar todas las Task previamente persistidas del Task_Repository
