# Implementation Plan: Task Management API

## Overview

Este plan implementa una API REST de gestión de tareas usando Java Spring Boot con arquitectura de tres capas (Controller, Service, Repository). La implementación sigue un enfoque incremental: primero la estructura base y modelos, luego los endpoints CRUD uno por uno, y finalmente la integración completa con testing exhaustivo usando tanto unit tests como property-based tests con jqwik.

## Tasks

- [x] 1. Configurar proyecto Spring Boot y estructura base
  - Crear proyecto Spring Boot con dependencias: Spring Web, Spring Data JPA, H2 Database, Validation, Lombok
  - Configurar application.properties con H2 y configuración de JPA
  - Agregar dependencia de jqwik para property-based testing
  - Crear estructura de paquetes: controller, service, repository, model, dto, exception
  - _Requirements: 6.1, 6.2, 6.3, 6.4_

- [x] 2. Implementar modelo de datos y entidad Task
  - [x] 2.1 Crear entidad Task con anotaciones JPA
    - Implementar campos: id, description, completed, createdAt
    - Agregar anotación @PrePersist para establecer createdAt automáticamente
    - Incluir validaciones a nivel de entidad
    - _Requirements: 1.2, 1.3, 6.1_
  
  - [x] 2.2 Escribir property test para creación válida de tareas
    - **Property 1: Creación válida de tareas**
    - **Validates: Requirements 1.1, 1.2, 1.3, 1.4**
  
  - [x] 2.3 Escribir property test para round-trip de persistencia
    - **Property 13: Round-trip de persistencia en creación**
    - **Validates: Requirements 6.1**

- [x] 3. Crear DTOs y clases de respuesta
  - [x] 3.1 Implementar CreateTaskRequest con validaciones
    - Agregar anotaciones @NotNull y @NotBlank en description
    - _Requirements: 1.5, 1.6_
  
  - [x] 3.2 Implementar TaskResponse para serialización
    - Incluir todos los campos: id, description, completed, createdAt
    - _Requirements: 2.2_
  
  - [x] 3.3 Implementar ErrorResponse para manejo de errores
    - Incluir campos: status, message, timestamp
    - _Requirements: 5.1, 5.2_

- [x] 4. Implementar capa de repositorio
  - [x] 4.1 Crear interface TaskRepository extendiendo JpaRepository
    - Spring Data JPA proporciona implementaciones automáticas
    - _Requirements: 6.1, 6.2, 6.3_
  
  - [x] 4.2 Escribir unit tests para operaciones básicas de repositorio
    - Test de save, findAll, findById, deleteById
    - Verificar persistencia en H2
    - _Requirements: 6.1, 6.2, 6.3_

- [x] 5. Implementar capa de servicio
  - [x] 5.1 Crear TaskService con lógica de negocio
    - Implementar createTask: validar descripción y persistir
    - Implementar getAllTasks: recuperar todas las tareas
    - Implementar completeTask: actualizar estado y manejar TaskNotFoundException
    - Implementar deleteTask: eliminar y manejar TaskNotFoundException
    - Implementar findById: buscar tarea por ID
    - _Requirements: 1.1, 2.1, 3.1, 4.1_
  
  - [x] 5.2 Escribir unit tests para TaskService
    - Test de cada método con casos válidos e inválidos
    - Mockear TaskRepository
    - Verificar lanzamiento de excepciones apropiadas
    - _Requirements: 1.1, 2.1, 3.1, 3.3, 4.1, 4.3_

- [x] 6. Implementar manejo de excepciones
  - [x] 6.1 Crear jerarquía de excepciones personalizadas
    - Implementar TaskException como excepción base
    - Implementar TaskNotFoundException para recursos no encontrados
    - Implementar InvalidTaskException para validación de negocio
    - _Requirements: 3.3, 4.3, 5.1_
  
  - [x] 6.2 Crear GlobalExceptionHandler con @RestControllerAdvice
    - Manejar TaskNotFoundException → 404
    - Manejar MethodArgumentNotValidException → 400
    - Manejar HttpMessageNotReadableException → 400
    - Manejar Exception genérica → 500 sin exponer detalles
    - _Requirements: 5.1, 5.2, 5.3, 5.4_
  
  - [x] 6.3 Escribir property test para mensajes de error descriptivos
    - **Property 11: Errores contienen mensajes descriptivos**
    - **Validates: Requirements 5.1**
  
  - [x] 6.4 Escribir property test para errores internos sin detalles
    - **Property 12: Errores internos retornan 500 sin detalles de implementación**
    - **Validates: Requirements 5.4**

- [x] 7. Checkpoint - Verificar capas base
  - Ensure all tests pass, ask the user if questions arise.

- [x] 8. Implementar endpoint POST /api/tasks (Crear tarea)
  - [x] 8.1 Crear método createTask en TaskController
    - Aceptar @RequestBody @Valid CreateTaskRequest
    - Llamar a taskService.createTask
    - Retornar ResponseEntity con TaskResponse y código 201
    - _Requirements: 1.1, 1.2, 1.3, 1.4_
  
  - [x] 8.2 Escribir property test para rechazo de whitespace
    - **Property 2: Rechazo de descripciones con solo whitespace**
    - **Validates: Requirements 1.6**
  
  - [x] 8.3 Escribir unit tests para endpoint POST
    - Test con descripción válida → 201
    - Test con descripción null → 400
    - Test con descripción vacía → 400
    - Test con JSON inválido → 400
    - _Requirements: 1.4, 1.5, 1.6, 5.3_

- [x] 9. Implementar endpoint GET /api/tasks (Listar tareas)
  - [x] 9.1 Crear método getAllTasks en TaskController
    - Llamar a taskService.getAllTasks
    - Retornar ResponseEntity con List<TaskResponse> y código 200
    - _Requirements: 2.1, 2.2_
  
  - [x] 9.2 Escribir property test para listar todas las tareas
    - **Property 3: Listar retorna todas las tareas**
    - **Validates: Requirements 2.1**
  
  - [x] 9.3 Escribir property test para integridad de campos
    - **Property 4: Integridad de campos en respuestas**
    - **Validates: Requirements 2.2**
  
  - [x] 9.4 Escribir unit tests para endpoint GET
    - Test con tareas existentes → 200 con lista
    - Test sin tareas → 200 con lista vacía
    - Verificar que todos los campos están presentes
    - _Requirements: 2.1, 2.2, 2.3_

- [x] 10. Implementar endpoint PUT /api/tasks/{id}/complete (Completar tarea)
  - [x] 10.1 Crear método completeTask en TaskController
    - Aceptar @PathVariable Long id
    - Llamar a taskService.completeTask
    - Retornar ResponseEntity con TaskResponse y código 200
    - Manejar TaskNotFoundException → 404
    - _Requirements: 3.1, 3.2, 3.3_
  
  - [x] 10.2 Escribir property test para actualización de estado
    - **Property 5: Completar tarea actualiza estado**
    - **Validates: Requirements 3.1, 3.2**
  
  - [x] 10.3 Escribir property test para ID inexistente
    - **Property 6: ID inexistente en complete retorna 404**
    - **Validates: Requirements 3.3**
  
  - [x] 10.4 Escribir property test para idempotencia
    - **Property 7: Idempotencia de completar tareas**
    - **Validates: Requirements 3.4**
  
  - [x] 10.5 Escribir property test para round-trip de actualización
    - **Property 14: Round-trip de persistencia en actualización**
    - **Validates: Requirements 6.2**
  
  - [x] 10.6 Escribir unit tests para endpoint PUT
    - Test con ID válido → 200 con tarea completada
    - Test con ID inexistente → 404
    - Test de idempotencia: completar dos veces la misma tarea
    - _Requirements: 3.1, 3.2, 3.3, 3.4_

- [x] 11. Implementar endpoint DELETE /api/tasks/{id} (Eliminar tarea)
  - [x] 11.1 Crear método deleteTask en TaskController
    - Aceptar @PathVariable Long id
    - Llamar a taskService.deleteTask
    - Retornar ResponseEntity con código 204
    - Manejar TaskNotFoundException → 404
    - _Requirements: 4.1, 4.2, 4.3_
  
  - [x] 11.2 Escribir property test para eliminación exitosa
    - **Property 8: Eliminación remueve tarea del sistema**
    - **Validates: Requirements 4.1, 4.4**
  
  - [x] 11.3 Escribir property test para código 204
    - **Property 9: DELETE exitoso retorna 204**
    - **Validates: Requirements 4.2**
  
  - [x] 11.4 Escribir property test para ID inexistente en DELETE
    - **Property 10: ID inexistente en DELETE retorna 404**
    - **Validates: Requirements 4.3**
  
  - [x] 11.5 Escribir property test para persistencia de eliminación
    - **Property 15: Persistencia de eliminación**
    - **Validates: Requirements 6.3**
  
  - [x] 11.6 Escribir unit tests para endpoint DELETE
    - Test con ID válido → 204
    - Test con ID inexistente → 404
    - Verificar que la tarea no aparece en GET después de DELETE
    - _Requirements: 4.1, 4.2, 4.3, 4.4_

- [x] 12. Checkpoint - Verificar todos los endpoints CRUD
  - Ensure all tests pass, ask the user if questions arise.

- [x] 13. Implementar tests de integración end-to-end
  - [x] 13.1 Crear TaskIntegrationTest con @SpringBootTest
    - Test de flujo completo CRUD: crear → listar → completar → eliminar
    - Usar TestRestTemplate para llamadas HTTP reales
    - Verificar persistencia en H2 entre operaciones
    - _Requirements: 1.1, 2.1, 3.1, 4.1, 6.1, 6.2, 6.3_
  
  - [x] 13.2 Escribir property test para recuperación después de reinicio
    - **Property 16: Recuperación después de reinicio**
    - **Validates: Requirements 6.4**
  
  - [x] 13.3 Escribir tests de integración adicionales
    - Test de múltiples operaciones concurrentes
    - Test de transacciones y rollback en errores
    - Test de configuración de Spring Boot
    - _Requirements: 6.1, 6.2, 6.3, 6.4_

- [x] 14. Configurar y validar cobertura de tests
  - [x] 14.1 Configurar JaCoCo para reportes de cobertura
    - Agregar plugin de JaCoCo en pom.xml
    - Configurar umbrales mínimos: 80% líneas, 75% branches
    - _Requirements: Todos_
  
  - [x] 14.2 Ejecutar suite completa de tests y verificar cobertura
    - Ejecutar mvn clean test
    - Generar reporte de cobertura
    - Verificar que todos los property tests ejecutan 100 iteraciones
    - Confirmar que todas las 16 propiedades tienen su property test correspondiente
    - _Requirements: Todos_

- [x] 15. Checkpoint final - Validación completa
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Las tareas marcadas con `*` son opcionales y pueden omitirse para un MVP más rápido
- Cada tarea referencia los requisitos específicos para trazabilidad
- Los checkpoints aseguran validación incremental del progreso
- Los property tests validan propiedades universales de corrección (16 propiedades totales)
- Los unit tests validan ejemplos específicos y casos edge
- La implementación sigue el patrón de capas de Spring Boot para mantenibilidad
- Se usa H2 en memoria para desarrollo y testing, pero el diseño permite cambiar a PostgreSQL/MySQL en producción
