## Why

Se necesita una API REST para gestión de tareas que permita realizar operaciones CRUD básicas. El objetivo es contar con un servicio backend funcional construido con Java Spring Boot y base de datos H2 en memoria, adecuado para desarrollo, pruebas y demostración.

## What Changes

- Crear un proyecto Spring Boot con una API REST completa para gestión de tareas
- Implementar modelo de tarea con título (obligatorio) y descripción (opcional)
- Exponer endpoints para crear, listar, obtener por ID, marcar como completada y eliminar tareas
- Configurar base de datos H2 en memoria para persistencia
- Implementar manejo de errores con códigos HTTP apropiados (400, 404, 500)

## Capabilities

### New Capabilities

- `task-crud`: Operaciones CRUD sobre tareas (crear, listar, obtener por ID, eliminar) con validación de campos obligatorios
- `task-completion`: Marcar tareas como completadas mediante endpoint dedicado
- `error-handling`: Manejo centralizado de errores con respuestas HTTP estandarizadas (400 Bad Request, 404 Not Found, 500 Internal Server Error)

### Modified Capabilities

_(ninguna - proyecto nuevo)_

## Impact

- **Código nuevo**: Proyecto Spring Boot completo (controller, service, repository, model, exception handler)
- **APIs**: Endpoints REST bajo `/api/tareas`
- **Dependencias**: Spring Boot Starter Web, Spring Boot Starter Data JPA, H2 Database
- **Sistemas**: Ningún sistema existente afectado (proyecto greenfield)
