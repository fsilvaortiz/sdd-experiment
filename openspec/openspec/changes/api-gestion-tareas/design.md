## Context

Proyecto greenfield para una API REST de gestión de tareas. No existe código previo ni sistemas legados. El stack elegido es Java con Spring Boot y H2 en memoria, orientado a desarrollo, pruebas y demostración.

La API expondrá endpoints bajo `/api/tareas` para operaciones CRUD y marcado de completado, siguiendo convenciones REST estándar.

## Goals / Non-Goals

**Goals:**
- API REST funcional con operaciones completas sobre tareas
- Manejo de errores consistente con códigos HTTP apropiados
- Estructura de proyecto clara siguiendo convenciones Spring Boot
- Persistencia con H2 en memoria para facilitar pruebas

**Non-Goals:**
- Autenticación o autorización de usuarios
- Paginación o filtrado avanzado en listados
- Persistencia durable (disco, PostgreSQL, MySQL)
- Documentación Swagger/OpenAPI
- Tests unitarios o de integración (pueden añadirse en un cambio futuro)

## Decisions

### 1. Arquitectura en capas (Controller → Service → Repository)

**Decisión**: Usar el patrón estándar de tres capas de Spring Boot.

**Alternativas consideradas**:
- Arquitectura hexagonal: demasiada ceremonia para un CRUD simple
- Controller directo a Repository: pierde la capa de lógica de negocio (ej. validación de completado)

**Rationale**: Es el patrón idiomático de Spring Boot, suficiente para la complejidad del proyecto y fácil de extender.

### 2. Modelo de datos

**Decisión**: Entidad `Tarea` con los campos:
- `id` (Long, auto-generado)
- `titulo` (String, obligatorio, no vacío)
- `descripcion` (String, opcional)
- `completada` (boolean, default false)
- `fechaCreacion` (LocalDateTime, auto-asignada)

**Alternativas consideradas**:
- Añadir campos de prioridad, fecha límite, categorías: fuera de alcance según la propuesta
- Usar UUID como ID: Long auto-incremental es más simple para H2 y suficiente para este caso

**Rationale**: Campos mínimos que cubren los requisitos sin sobre-ingeniería.

### 3. Endpoint de completado como PATCH

**Decisión**: Usar `PATCH /api/tareas/{id}/completar` para marcar una tarea como completada.

**Alternativas consideradas**:
- `PUT /api/tareas/{id}` con body completo: obliga al cliente a enviar todos los campos
- Campo en el body del `PUT`: mezcla actualización general con acción específica

**Rationale**: PATCH refleja una modificación parcial del recurso. Un endpoint dedicado hace la intención explícita y la API más clara.

### 4. Manejo centralizado de errores con @RestControllerAdvice

**Decisión**: Usar un `GlobalExceptionHandler` con `@RestControllerAdvice` que capture excepciones y retorne respuestas JSON uniformes.

**Formato de error**:
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Tarea con ID 5 no encontrada"
}
```

**Alternativas consideradas**:
- Try-catch en cada controller: código duplicado, inconsistente
- Respuestas de error por defecto de Spring: exponen stack traces, no son user-friendly

**Rationale**: Centralizar garantiza consistencia y facilita mantenimiento.

### 5. Estructura de paquetes

```
com.example.tareas/
├── TareasApplication.java
├── controller/
│   └── TareaController.java
├── model/
│   └── Tarea.java
├── repository/
│   └── TareaRepository.java
├── service/
│   └── TareaService.java
└── exception/
    ├── TareaNotFoundException.java
    └── GlobalExceptionHandler.java
```

**Rationale**: Organización por capa técnica, estándar para proyectos Spring Boot de este tamaño.

## Risks / Trade-offs

- **[Datos volátiles]** → H2 en memoria pierde datos al reiniciar. Aceptable para el propósito del proyecto (desarrollo/demo). Migrar a una BD persistente solo requiere cambiar `application.properties`.
- **[Sin validación avanzada]** → Solo se valida título obligatorio. Suficiente para los requisitos actuales.
- **[Sin paginación]** → El listado devuelve todas las tareas. Aceptable para volúmenes bajos; se puede añadir paginación con `Pageable` si crece.
