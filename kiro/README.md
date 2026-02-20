# Task Management API

REST API para gestión de tareas construida con Java Spring Boot.

## Estructura del Proyecto

```
task-management-api/
├── src/
│   ├── main/
│   │   ├── java/com/taskmanagement/
│   │   │   ├── TaskManagementApiApplication.java  # Clase principal
│   │   │   ├── controller/                        # Controladores REST
│   │   │   ├── service/                           # Lógica de negocio
│   │   │   ├── repository/                        # Acceso a datos
│   │   │   ├── model/                             # Entidades JPA
│   │   │   ├── dto/                               # DTOs para API
│   │   │   └── exception/                         # Excepciones personalizadas
│   │   └── resources/
│   │       └── application.properties             # Configuración
│   └── test/
│       └── java/com/taskmanagement/               # Tests
├── pom.xml                                        # Dependencias Maven
└── README.md
```

## Tecnologías

- **Java 17**
- **Spring Boot 3.2.0**
  - Spring Web
  - Spring Data JPA
  - Spring Validation
- **H2 Database** (en memoria)
- **Lombok** (reducción de boilerplate)
- **jqwik 1.7.4** (property-based testing)
- **JUnit 5** (unit testing)

## Configuración

La aplicación usa H2 como base de datos en memoria. La configuración se encuentra en `application.properties`:

- **Puerto**: 8080
- **Base de datos**: H2 en memoria (jdbc:h2:mem:taskdb)
- **Consola H2**: Habilitada en `/h2-console`
- **JPA**: DDL auto-generado (create-drop)

## Comandos Maven

```bash
# Compilar el proyecto
mvn clean compile

# Ejecutar tests
mvn test

# Ejecutar la aplicación
mvn spring-boot:run

# Empaquetar
mvn clean package
```

## Próximos Pasos

Este es el proyecto base. Los siguientes pasos incluyen:
1. Implementar entidad Task
2. Crear DTOs (CreateTaskRequest, TaskResponse, ErrorResponse)
3. Implementar repositorio TaskRepository
4. Implementar servicio TaskService
5. Implementar controlador TaskController
6. Agregar manejo global de excepciones
7. Escribir tests unitarios y property-based tests

## Documentación

Para más detalles sobre los requisitos y diseño, consultar:
- `.kiro/specs/task-management-api/requirements.md`
- `.kiro/specs/task-management-api/design.md`
- `.kiro/specs/task-management-api/tasks.md`
