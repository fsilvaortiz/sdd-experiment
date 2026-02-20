## 1. Proyecto y configuración

- [x] 1.1 Crear estructura del proyecto Spring Boot con Maven (pom.xml con dependencias: spring-boot-starter-web, spring-boot-starter-data-jpa, h2)
- [x] 1.2 Crear clase principal `TareasApplication.java` con `@SpringBootApplication`
- [x] 1.3 Configurar `application.properties` con H2 en memoria, consola H2 habilitada, y naming strategy

## 2. Modelo de datos

- [x] 2.1 Crear entidad JPA `Tarea` con campos: id (Long, auto-generado), titulo (String, no nulo, no vacío), descripcion (String, opcional), completada (boolean, default false), fechaCreacion (LocalDateTime, auto-asignada)

## 3. Capa de persistencia

- [x] 3.1 Crear interfaz `TareaRepository` extendiendo `JpaRepository<Tarea, Long>`

## 4. Capa de servicio

- [x] 4.1 Crear `TareaService` con métodos: crearTarea, listarTareas, obtenerPorId, completarTarea, eliminarTarea
- [x] 4.2 Implementar lógica de negocio: validación de existencia antes de obtener/completar/eliminar, asignación de fechaCreacion en creación

## 5. Manejo de errores

- [x] 5.1 Crear excepción `TareaNotFoundException` (extiende RuntimeException) con mensaje que incluya el ID
- [x] 5.2 Crear `GlobalExceptionHandler` con `@RestControllerAdvice` que maneje TareaNotFoundException (404), MethodArgumentNotValidException (400), y excepciones genéricas (500) con formato JSON uniforme: {status, error, message}

## 6. Capa de controlador

- [x] 6.1 Crear `TareaController` con `@RestController` y `@RequestMapping("/api/tareas")`
- [x] 6.2 Implementar `POST /api/tareas` — crear tarea, retorna 201 Created
- [x] 6.3 Implementar `GET /api/tareas` — listar todas las tareas, retorna 200 OK
- [x] 6.4 Implementar `GET /api/tareas/{id}` — obtener tarea por ID, retorna 200 OK o 404
- [x] 6.5 Implementar `PATCH /api/tareas/{id}/completar` — marcar como completada, retorna 200 OK o 404
- [x] 6.6 Implementar `DELETE /api/tareas/{id}` — eliminar tarea, retorna 204 No Content o 404

## 7. Validación

- [x] 7.1 Añadir anotaciones de validación en el modelo (`@NotNull`, `@NotBlank` en titulo) y `@Valid` en el controller para activar validación automática
