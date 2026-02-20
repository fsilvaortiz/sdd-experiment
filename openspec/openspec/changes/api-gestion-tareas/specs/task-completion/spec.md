## ADDED Requirements

### Requirement: Marcar tarea como completada
El sistema SHALL permitir marcar una tarea como completada mediante `PATCH /api/tareas/{id}/completar`. El sistema MUST establecer el campo `completada` a `true` y retornar la tarea actualizada. El código de respuesta MUST ser `200 OK`.

#### Scenario: Completar tarea pendiente
- **WHEN** existe una tarea con ID 1 con `completada: false` y se envía `PATCH /api/tareas/1/completar`
- **THEN** el sistema retorna `200 OK` con la tarea actualizada donde `completada` es `true`

#### Scenario: Completar tarea ya completada
- **WHEN** existe una tarea con ID 1 con `completada: true` y se envía `PATCH /api/tareas/1/completar`
- **THEN** el sistema retorna `200 OK` con la tarea donde `completada` sigue siendo `true` (operación idempotente)

#### Scenario: Completar tarea inexistente
- **WHEN** no existe una tarea con ID 99 y se envía `PATCH /api/tareas/99/completar`
- **THEN** el sistema retorna `404 Not Found` con mensaje de error
