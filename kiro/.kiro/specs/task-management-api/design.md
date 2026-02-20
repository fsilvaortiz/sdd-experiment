# Design Document: Task Management API

## Overview

Esta API REST proporciona operaciones CRUD completas para la gestión de tareas. Construida con Java Spring Boot, la API expone endpoints HTTP estándar que permiten a los clientes crear, listar, actualizar y eliminar tareas. El diseño sigue los principios REST y utiliza códigos de estado HTTP apropiados para comunicar el resultado de las operaciones.

La arquitectura se basa en el patrón de capas de Spring Boot, separando claramente las responsabilidades entre controladores (capa de presentación), servicios (lógica de negocio) y repositorios (acceso a datos). Esta separación facilita el mantenimiento, las pruebas y la extensibilidad futura.

## Architecture

La aplicación sigue una arquitectura de tres capas:

### Controller Layer (Capa de Presentación)
- **TaskController**: Maneja las solicitudes HTTP entrantes y las respuestas
- Responsabilidades:
  - Validación de entrada a nivel HTTP
  - Mapeo de solicitudes a operaciones de servicio
  - Transformación de respuestas y códigos de estado HTTP
  - Manejo de excepciones a nivel de API

### Service Layer (Capa de Lógica de Negocio)
- **TaskService**: Contiene la lógica de negocio para operaciones de tareas
- Responsabilidades:
  - Validación de reglas de negocio
  - Coordinación de operaciones entre componentes
  - Transformación de datos entre capas
  - Lanzamiento de excepciones de dominio

### Repository Layer (Capa de Acceso a Datos)
- **TaskRepository**: Interface de Spring Data JPA para persistencia
- Responsabilidades:
  - Operaciones CRUD sobre la base de datos
  - Consultas personalizadas si son necesarias
  - Gestión de transacciones

### Flujo de Datos

```
Client Request → TaskController → TaskService → TaskRepository → Database
                       ↓              ↓              ↓
                  Validation    Business Logic   Persistence
                       ↓              ↓              ↓
Client Response ← HTTP Response ← Domain Model ← Entity
```

## Components and Interfaces

### TaskController

```java
@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    
    @PostMapping
    ResponseEntity<TaskResponse> createTask(@RequestBody @Valid CreateTaskRequest request);
    
    @GetMapping
    ResponseEntity<List<TaskResponse>> getAllTasks();
    
    @PutMapping("/{id}/complete")
    ResponseEntity<TaskResponse> completeTask(@PathVariable Long id);
    
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteTask(@PathVariable Long id);
}
```

### TaskService

```java
@Service
public interface TaskService {
    
    Task createTask(String description);
    
    List<Task> getAllTasks();
    
    Task completeTask(Long id) throws TaskNotFoundException;
    
    void deleteTask(Long id) throws TaskNotFoundException;
    
    Optional<Task> findById(Long id);
}
```

### TaskRepository

```java
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    // Spring Data JPA proporciona implementaciones automáticas
    // de save(), findAll(), findById(), deleteById(), etc.
}
```

### DTOs (Data Transfer Objects)

**CreateTaskRequest**
```java
public class CreateTaskRequest {
    @NotNull(message = "Description cannot be null")
    @NotBlank(message = "Description cannot be empty")
    private String description;
}
```

**TaskResponse**
```java
public class TaskResponse {
    private Long id;
    private String description;
    private boolean completed;
    private LocalDateTime createdAt;
}
```

**ErrorResponse**
```java
public class ErrorResponse {
    private int status;
    private String message;
    private LocalDateTime timestamp;
}
```

## Data Models

### Task Entity

```java
@Entity
@Table(name = "tasks")
public class Task {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String description;
    
    @Column(nullable = false)
    private boolean completed = false;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
```

### Database Schema

```sql
CREATE TABLE tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    description VARCHAR(255) NOT NULL,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL
);
```

### Invariantes del Modelo
- `id` es único y generado automáticamente
- `description` nunca es null o vacío
- `completed` es siempre true o false (nunca null)
- `createdAt` se establece una vez en la creación y nunca cambia
- Una vez que `completed` es true, puede permanecer true (idempotencia)


## Correctness Properties

*Una propiedad es una característica o comportamiento que debe ser verdadero en todas las ejecuciones válidas de un sistema - esencialmente, una declaración formal sobre lo que el sistema debe hacer. Las propiedades sirven como puente entre especificaciones legibles por humanos y garantías de corrección verificables por máquinas.*

### Property 1: Creación válida de tareas

*Para cualquier* descripción válida (no nula, no vacía), cuando se crea una tarea, el sistema debe retornar una tarea con: (1) un ID único no nulo, (2) la misma descripción proporcionada, (3) estado completed=false, (4) un timestamp createdAt válido, y (5) código HTTP 201.

**Validates: Requirements 1.1, 1.2, 1.3, 1.4**

### Property 2: Rechazo de descripciones con solo whitespace

*Para cualquier* string compuesto únicamente de caracteres de espacio en blanco (espacios, tabs, newlines), intentar crear una tarea debe resultar en un error con código HTTP 400.

**Validates: Requirements 1.6**

### Property 3: Listar retorna todas las tareas

*Para cualquier* conjunto de tareas creadas en el sistema, una solicitud GET debe retornar exactamente todas esas tareas con código HTTP 200, sin omitir ni duplicar ninguna.

**Validates: Requirements 2.1**

### Property 4: Integridad de campos en respuestas

*Para cualquier* tarea retornada por el endpoint GET, la respuesta debe incluir todos los campos requeridos: id (no nulo), description (no vacía), completed (booleano), y createdAt (timestamp válido).

**Validates: Requirements 2.2**

### Property 5: Completar tarea actualiza estado

*Para cualquier* tarea existente con completed=false, cuando se envía una solicitud PUT/PATCH para completarla, el sistema debe: (1) actualizar completed=true, (2) retornar la tarea actualizada, y (3) retornar código HTTP 200.

**Validates: Requirements 3.1, 3.2**

### Property 6: ID inexistente en complete retorna 404

*Para cualquier* ID que no corresponda a una tarea existente, intentar completar esa tarea debe resultar en un error con código HTTP 404.

**Validates: Requirements 3.3**

### Property 7: Idempotencia de completar tareas

*Para cualquier* tarea, completarla múltiples veces debe producir el mismo resultado: completed=true y los mismos valores en todos los demás campos. La segunda y subsecuentes operaciones no deben cambiar el estado.

**Validates: Requirements 3.4**

### Property 8: Eliminación remueve tarea del sistema

*Para cualquier* tarea existente, cuando se elimina con DELETE, intentar recuperarla posteriormente (por GET con su ID o en la lista completa) debe indicar que la tarea ya no existe.

**Validates: Requirements 4.1, 4.4**

### Property 9: DELETE exitoso retorna 204

*Para cualquier* tarea existente, cuando se elimina con DELETE, el sistema debe retornar código HTTP 204 (No Content).

**Validates: Requirements 4.2**

### Property 10: ID inexistente en DELETE retorna 404

*Para cualquier* ID que no corresponda a una tarea existente, intentar eliminar esa tarea debe resultar en un error con código HTTP 404.

**Validates: Requirements 4.3**

### Property 11: Errores contienen mensajes descriptivos

*Para cualquier* operación que resulte en un error (4xx o 5xx), la respuesta debe incluir un mensaje de error no vacío que describa el problema.

**Validates: Requirements 5.1**

### Property 12: Errores internos retornan 500 sin detalles de implementación

*Para cualquier* error interno del servidor (excepciones no manejadas, fallos de base de datos, etc.), el sistema debe retornar código HTTP 500 con un mensaje genérico que no exponga stack traces, nombres de clases internas, o detalles de implementación.

**Validates: Requirements 5.4**

### Property 13: Round-trip de persistencia en creación

*Para cualquier* tarea creada, inmediatamente después de la creación, recuperar esa tarea por su ID debe retornar una tarea con los mismos valores en todos los campos.

**Validates: Requirements 6.1**

### Property 14: Round-trip de persistencia en actualización

*Para cualquier* tarea existente, después de completarla, recuperar esa tarea por su ID debe retornar una tarea con completed=true y todos los demás campos sin cambios.

**Validates: Requirements 6.2**

### Property 15: Persistencia de eliminación

*Para cualquier* tarea existente, después de eliminarla, intentar recuperarla por su ID debe resultar en un error 404, confirmando que la eliminación fue persistida.

**Validates: Requirements 6.3**

### Property 16: Recuperación después de reinicio

*Para cualquier* conjunto de tareas creadas y persistidas, después de simular un reinicio del sistema (cerrar y reabrir la conexión al repositorio), todas las tareas deben ser recuperables con los mismos valores.

**Validates: Requirements 6.4**

## Error Handling

### Exception Hierarchy

```java
// Excepción base para el dominio
public class TaskException extends RuntimeException {
    public TaskException(String message) {
        super(message);
    }
}

// Excepción para recursos no encontrados
public class TaskNotFoundException extends TaskException {
    public TaskNotFoundException(Long id) {
        super("Task not found with id: " + id);
    }
}

// Excepción para validación de negocio
public class InvalidTaskException extends TaskException {
    public InvalidTaskException(String message) {
        super(message);
    }
}
```

### Global Exception Handler

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTaskNotFound(TaskNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(
            HttpStatus.NOT_FOUND.value(),
            ex.getMessage(),
            LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.joining(", "));
        
        ErrorResponse error = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            message,
            LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleJsonParseError(HttpMessageNotReadableException ex) {
        ErrorResponse error = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            "Invalid JSON format",
            LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleInternalError(Exception ex) {
        // Log the actual exception for debugging
        // but don't expose details to client
        ErrorResponse error = new ErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "An internal error occurred",
            LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
```

### Error Response Codes

| Código | Situación | Ejemplo |
|--------|-----------|---------|
| 200 OK | Operación exitosa (GET, PUT) | Listar tareas, completar tarea |
| 201 Created | Recurso creado exitosamente | Crear nueva tarea |
| 204 No Content | Eliminación exitosa | Eliminar tarea |
| 400 Bad Request | Validación fallida o JSON inválido | Descripción vacía, JSON malformado |
| 404 Not Found | Recurso no existe | ID de tarea inexistente |
| 500 Internal Server Error | Error del servidor | Fallo de base de datos, excepción no manejada |

## Testing Strategy

### Enfoque Dual de Testing

Esta API requiere dos tipos complementarios de pruebas para garantizar corrección completa:

1. **Unit Tests**: Verifican ejemplos específicos, casos edge, y condiciones de error
2. **Property-Based Tests**: Verifican propiedades universales a través de múltiples entradas generadas

Ambos tipos son necesarios: los unit tests capturan bugs concretos y casos específicos, mientras que los property tests verifican corrección general a través de muchas combinaciones de entrada.

### Property-Based Testing

**Framework**: Utilizaremos **jqwik** (https://jqwik.net/), una biblioteca de property-based testing para Java que se integra con JUnit 5.

**Configuración**:
```xml
<dependency>
    <groupId>net.jqwik</groupId>
    <artifactId>jqwik</artifactId>
    <version>1.7.4</version>
    <scope>test</scope>
</dependency>
```

**Requisitos para Property Tests**:
- Cada test debe ejecutar mínimo 100 iteraciones (configurado con `@Property(tries = 100)`)
- Cada test debe referenciar su propiedad del documento de diseño mediante un comentario
- Formato del tag: `// Feature: task-management-api, Property {número}: {texto de la propiedad}`
- Cada propiedad de corrección debe ser implementada por UN SOLO property-based test

**Ejemplo de Property Test**:
```java
class TaskPropertyTests {
    
    // Feature: task-management-api, Property 1: Creación válida de tareas
    @Property(tries = 100)
    void validTaskCreationHasCorrectProperties(
        @ForAll @NotBlank @StringLength(min = 1, max = 255) String description
    ) {
        TaskResponse response = taskController.createTask(
            new CreateTaskRequest(description)
        ).getBody();
        
        assertThat(response.getId()).isNotNull();
        assertThat(response.getDescription()).isEqualTo(description);
        assertThat(response.isCompleted()).isFalse();
        assertThat(response.getCreatedAt()).isNotNull();
    }
    
    // Feature: task-management-api, Property 2: Rechazo de descripciones con solo whitespace
    @Property(tries = 100)
    void whitespaceOnlyDescriptionsAreRejected(
        @ForAll("whitespaceStrings") String whitespace
    ) {
        assertThatThrownBy(() -> 
            taskController.createTask(new CreateTaskRequest(whitespace))
        ).isInstanceOf(MethodArgumentNotValidException.class);
    }
    
    @Provide
    Arbitrary<String> whitespaceStrings() {
        return Arbitraries.strings()
            .withCharRange(' ', ' ')
            .ofMinLength(1)
            .ofMaxLength(50);
    }
}
```

### Unit Testing

**Framework**: JUnit 5 + Mockito + Spring Boot Test

**Áreas de Enfoque**:
- Casos edge específicos (lista vacía, JSON inválido, null values)
- Ejemplos concretos de cada operación CRUD
- Integración entre capas (controller → service → repository)
- Validación de códigos de estado HTTP específicos
- Manejo de excepciones específicas

**Ejemplo de Unit Test**:
```java
@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void shouldReturnEmptyListWhenNoTasks() throws Exception {
        mockMvc.perform(get("/api/tasks"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());
    }
    
    @Test
    void shouldReturn400WhenDescriptionIsNull() throws Exception {
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").exists());
    }
    
    @Test
    void shouldReturn400WhenJsonIsInvalid() throws Exception {
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid json"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Invalid JSON format"));
    }
}
```

### Test Coverage Goals

- **Line Coverage**: Mínimo 80%
- **Branch Coverage**: Mínimo 75%
- **Property Tests**: Una prueba por cada propiedad de corrección (16 propiedades)
- **Unit Tests**: Mínimo 3-5 tests por endpoint, enfocados en edge cases y ejemplos específicos

### Integration Testing

Además de unit y property tests, se deben incluir tests de integración que:
- Usen una base de datos H2 en memoria
- Verifiquen el flujo completo desde HTTP request hasta persistencia
- Validen transacciones y rollback en casos de error
- Confirmen que la configuración de Spring Boot funciona correctamente

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase
class TaskIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void fullCrudWorkflow() {
        // Create
        CreateTaskRequest request = new CreateTaskRequest("Integration test task");
        ResponseEntity<TaskResponse> createResponse = 
            restTemplate.postForEntity("/api/tasks", request, TaskResponse.class);
        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        
        Long taskId = createResponse.getBody().getId();
        
        // Read
        ResponseEntity<TaskResponse[]> listResponse = 
            restTemplate.getForEntity("/api/tasks", TaskResponse[].class);
        assertThat(listResponse.getBody()).hasSize(1);
        
        // Update
        ResponseEntity<TaskResponse> completeResponse = 
            restTemplate.exchange("/api/tasks/" + taskId + "/complete", 
                HttpMethod.PUT, null, TaskResponse.class);
        assertThat(completeResponse.getBody().isCompleted()).isTrue();
        
        // Delete
        restTemplate.delete("/api/tasks/" + taskId);
        ResponseEntity<TaskResponse[]> afterDelete = 
            restTemplate.getForEntity("/api/tasks", TaskResponse[].class);
        assertThat(afterDelete.getBody()).isEmpty();
    }
}
```

### Continuous Testing

- Ejecutar todos los tests en cada commit (CI/CD pipeline)
- Property tests deben pasar con 100 iteraciones en CI
- Fallos en property tests deben reportar el caso que causó el fallo (jqwik hace esto automáticamente)
- Mantener un balance: no escribir demasiados unit tests cuando property tests ya cubren el comportamiento general
