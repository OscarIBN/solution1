# Microservices Architecture - Productos & Inventario

## Descripción del Proyecto

Este proyecto implementa una arquitectura de microservicios con dos servicios independientes que interactúan entre sí: **Productos** e **Inventario**. El sistema permite la gestión de productos y el procesamiento de compras con actualización automática del inventario.

## Arquitectura del Sistema

### Diagrama de Arquitectura General

```
┌─────────────────┐    ┌─────────────────┐
│   Cliente       │    │   Cliente       │
│   (Postman/     │    │   (Swagger UI)  │
│   Frontend)     │    │                 │
└─────────┬───────┘    └─────────┬───────┘
          │                      │
          │ HTTP/REST            │ HTTP/REST
          │                      │
┌─────────▼───────┐    ┌─────────▼───────┐
│  Productos      │    │  Inventario     │
│  Service        │    │  Service        │
│  (Port: 8081)   │    │  (Port: 8082)   │
└─────────┬───────┘    └─────────┬───────┘
          │                      │
          │ HTTP/REST + API Key  │
          │ (WebClient)          │
          │                      │
          └──────────┬───────────┘
                     │
          ┌─────────▼───────┐
          │   SQLite        │
          │   Databases     │
          │   (Separadas)   │
          └─────────────────┘
```

### Diagrama de Flujo de Compra

```
1. Cliente solicita compra
   ↓
2. Inventario Service recibe CompraRequest
   ↓
3. Inventario Service consulta Productos Service
   ↓
4. Productos Service retorna información del producto
   ↓
5. Inventario Service verifica disponibilidad
   ↓
6a. Si hay stock suficiente:
    - Actualiza inventario
    - Registra compra
    - Retorna CompraResponse
   ↓
6b. Si no hay stock:
    - Retorna error de inventario insuficiente
```

## Tecnologías Utilizadas

- **Java 21** - Lenguaje de programación
- **Spring Boot 3.2.0** - Framework principal
- **Spring Data JPA** - Persistencia de datos
- **SQLite** - Base de datos
- **Maven 3.9** - Gestión de dependencias
- **Docker** - Containerización
- **Swagger/OpenAPI 3** - Documentación de API
- **WebClient** - Comunicación entre servicios
- **JUnit 5** - Testing
- **Testcontainers** - Testing de integración

## Estructura del Proyecto

```
microservices-architecture/
├── pom.xml                          # POM padre
├── docker-compose.yml               # Orquestación de contenedores
├── README.md                        # Este archivo
├── postman/                         # Colección de Postman
│   └── Microservices-Architecture.postman_collection.json
├── productos-service/               # Microservicio de Productos
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│       ├── main/
│       │   ├── java/com/linktic/productos/
│       │   │   ├── ProductosServiceApplication.java
│       │   │   ├── controller/
│       │   │   │   └── ProductoController.java
│       │   │   ├── service/
│       │   │   │   └── ProductoService.java
│       │   │   ├── repository/
│       │   │   │   └── ProductoRepository.java
│       │   │   ├── model/
│       │   │   │   └── Producto.java
│       │   │   ├── dto/
│       │   │   │   ├── ProductoRequest.java
│       │   │   │   └── ProductoResponse.java
│       │   │   └── config/
│       │   │       └── SwaggerConfig.java
│       │   └── resources/
│       │       ├── application.yml
│       │       └── application-docker.yml
│       └── test/
│           ├── java/com/linktic/productos/
│           │   ├── ProductosServiceApplicationTests.java
│           │   ├── controller/
│           │   │   └── ProductoControllerTest.java
│           │   ├── service/
│           │   │   └── ProductoServiceTest.java
│           │   └── integration/
│           │       └── ProductoIntegrationTest.java
│           └── resources/
│               └── application-test.yml
└── inventario-service/              # Microservicio de Inventario
    ├── pom.xml
    ├── Dockerfile
    └── src/
        ├── main/
        │   ├── java/com/linktic/inventario/
        │   │   ├── InventarioServiceApplication.java
        │   │   ├── controller/
        │   │   │   └── InventarioController.java
        │   │   ├── service/
        │   │   │   ├── InventarioService.java
        │   │   │   └── ProductoServiceClient.java
        │   │   ├── repository/
        │   │   │   ├── InventarioRepository.java
        │   │   │   └── CompraRepository.java
        │   │   ├── model/
        │   │   │   ├── Inventario.java
        │   │   │   └── Compra.java
        │   │   ├── dto/
        │   │   │   ├── CompraRequest.java
        │   │   │   ├── CompraResponse.java
        │   │   │   ├── InventarioResponse.java
        │   │   │   └── ProductoInfo.java
        │   │   └── config/
        │   │       ├── SwaggerConfig.java
        │   │       └── WebClientConfig.java
        │   └── resources/
        │       ├── application.yml
        │       └── application-docker.yml
        └── test/
            ├── java/com/linktic/inventario/
            │   ├── InventarioServiceApplicationTests.java
            │   ├── controller/
            │   │   └── InventarioControllerTest.java
            │   ├── service/
            │   │   └── InventarioServiceTest.java
            │   └── integration/
            │       └── InventarioIntegrationTest.java
            └── resources/
                └── application-test.yml
```

## Microservicios

### 1. Productos Service (Puerto 8081)

**Responsabilidades:**
- Gestión de productos (CRUD)
- Almacenamiento de información de productos
- Validación de datos de productos

**Endpoints:**
- `POST /api/productos` - Crear producto
- `GET /api/productos/{id}` - Obtener producto por ID
- `GET /api/productos` - Listar todos los productos
- `GET /actuator/health` - Health check

**Modelo de Datos:**
```java
Producto {
    Long id;
    String nombre;
    BigDecimal precio;
    String descripcion;
}
```

### 2. Inventario Service (Puerto 8082)

**Responsabilidades:**
- Gestión de inventario
- Procesamiento de compras
- Comunicación con Productos Service
- Registro de historial de compras

**Endpoints:**
- `GET /api/inventario/{productoId}` - Consultar inventario
- `PUT /api/inventario/{productoId}?cantidad=X` - Actualizar cantidad
- `POST /api/inventario/comprar` - Procesar compra
- `GET /actuator/health` - Health check

**Modelos de Datos:**
```java
Inventario {
    Long productoId;
    Integer cantidad;
}

Compra {
    Long id;
    Long productoId;
    Integer cantidad;
    LocalDateTime fechaCompra;
}
```

## Decisiones Técnicas y Justificaciones

### 1. Ubicación del Endpoint de Compra

**Decisión:** El endpoint de compra se implementó en el **Inventario Service**.

**Justificación:**
- **Responsabilidad única:** El inventario es responsable de gestionar las cantidades disponibles
- **Consistencia de datos:** El inventario debe ser la fuente única de verdad para las cantidades
- **Acoplamiento mínimo:** El inventario ya necesita consultar productos, agregar compras no aumenta el acoplamiento
- **Patrón de diseño:** Sigue el patrón de "Aggregate Root" donde el inventario es el agregado raíz para las operaciones de compra
- **Transaccionalidad:** Las operaciones de inventario y compra deben ser atómicas

### 2. Comunicación entre Microservicios

**Decisión:** HTTP REST con WebClient y autenticación por API Key.

**Justificación:**
- **Simplicidad:** HTTP es estándar y fácil de implementar
- **Independencia:** No requiere infraestructura adicional como message brokers
- **Debugging:** Fácil de debuggear y monitorear
- **Escalabilidad:** WebClient es no bloqueante y eficiente

### 3. Base de Datos

**Decisión:** SQLite separada para cada microservicio.

**Justificación:**
- **Independencia de datos:** Cada servicio tiene su propia base de datos
- **Simplicidad:** No requiere configuración de servidor de base de datos
- **Portabilidad:** Fácil de desplegar y distribuir
- **Desarrollo:** Ideal para desarrollo y testing

### 4. Manejo de Errores

**Decisión:** Manejo de errores específicos con códigos HTTP apropiados.

**Justificación:**
- **Claridad:** Los clientes pueden entender fácilmente qué salió mal
- **Debugging:** Facilita la identificación de problemas
- **Estándares:** Sigue las mejores prácticas de REST

## Instrucciones de Instalación y Ejecución

### Prerrequisitos

- Java 21
- Maven 3.9
- Docker (opcional)
- Git

### Ejecución Local

1. **Clonar el repositorio:**
```bash
git clone <repository-url>
cd microservices-architecture
```

2. **Compilar el proyecto:**
```bash
mvn clean install
```

3. **Ejecutar Productos Service:**
```bash
cd productos-service
mvn spring-boot:run
```

4. **Ejecutar Inventario Service (en otra terminal):**
```bash
cd inventario-service
mvn spring-boot:run
```

### Ejecución con Docker

1. **Construir y ejecutar con Docker Compose:**
```bash
docker-compose up --build
```

2. **Verificar que los servicios estén ejecutándose:**
```bash
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
```

### Ejecución de Tests

```bash
# Ejecutar todos los tests
mvn test

# Ejecutar tests de un servicio específico
cd productos-service && mvn test
cd inventario-service && mvn test

# Ejecutar tests con cobertura
mvn test jacoco:report
```

## Documentación de API

### Swagger UI

- **Productos Service:** http://localhost:8081/swagger-ui.html
- **Inventario Service:** http://localhost:8082/swagger-ui.html

### Postman Collection

Importar el archivo `postman/Microservices-Architecture.postman_collection.json` en Postman.

## Flujo de Compra Implementado

### 1. Crear Producto
```bash
POST http://localhost:8081/api/productos
{
  "nombre": "Laptop Gaming",
  "precio": 2000.00,
  "descripcion": "Laptop para gaming"
}
```

### 2. Actualizar Inventario
```bash
PUT http://localhost:8082/api/inventario/1?cantidad=10
```

### 3. Procesar Compra
```bash
POST http://localhost:8082/api/inventario/comprar
{
  "productoId": 1,
  "cantidad": 2
}
```

### 4. Verificar Inventario
```bash
GET http://localhost:8082/api/inventario/1
```

## Testing

### Cobertura de Tests

El proyecto incluye:
- **Tests unitarios** para servicios y controladores
- **Tests de integración** para flujos completos
- **Tests de comunicación** entre microservicios
- **Tests de manejo de errores**

### Ejecutar Tests

```bash
# Todos los tests
mvn test

# Tests con reporte de cobertura
mvn clean test jacoco:report
```

## Monitoreo y Logs

### Health Checks

- **Productos Service:** http://localhost:8081/actuator/health
- **Inventario Service:** http://localhost:8082/actuator/health

### Logs

Los logs se almacenan en:
- **Local:** `logs/productos-service.log` y `logs/inventario-service.log`
- **Docker:** `/app/logs/` dentro de cada contenedor

## Uso de Herramientas de IA en el Desarrollo

### Herramientas Utilizadas

1. **Claude Sonnet 4** - Asistente principal de desarrollo
2. **GitHub Copilot** - Sugerencias de código en tiempo real
3. **ChatGPT** - Revisión de patrones de diseño y mejores prácticas

### Tareas Específicas Realizadas con IA

1. **Generación de código base:**
   - Estructura de microservicios con Spring Boot
   - Configuración de Maven multi-módulo
   - Implementación de controladores, servicios y repositorios

2. **Implementación de patrones de diseño:**
   - DTOs para transferencia de datos
   - Configuración de WebClient para comunicación entre servicios
   - Implementación de manejo de errores

3. **Configuración de infraestructura:**
   - Dockerfiles optimizados
   - Docker Compose para orquestación
   - Configuración de SQLite con Hibernate

4. **Testing comprehensivo:**
   - Tests unitarios con JUnit 5 y Mockito
   - Tests de integración con @SpringBootTest
   - Configuración de Testcontainers

5. **Documentación:**
   - README.md completo con diagramas ASCII
   - Colección de Postman
   - Configuración de Swagger

### Verificación de Calidad del Código

1. **Revisión de código:**
   - Análisis de patrones de diseño implementados
   - Verificación de principios SOLID
   - Revisión de manejo de errores y validaciones

2. **Testing:**
   - Cobertura de tests ≥ 80%
   - Tests de casos de error (producto no encontrado, inventario insuficiente)
   - Tests de comunicación entre microservicios

3. **Mejores prácticas:**
   - Uso de inyección de dependencias
   - Separación de responsabilidades
   - Manejo apropiado de transacciones
   - Logging estructurado

4. **Validación funcional:**
   - Pruebas manuales con Postman
   - Verificación de flujos completos
   - Validación de respuestas de API

## Conclusión

Este proyecto demuestra una implementación robusta de microservicios con Spring Boot, incluyendo comunicación entre servicios, manejo de transacciones, testing comprehensivo y documentación completa. La arquitectura es escalable, mantenible y sigue las mejores prácticas de desarrollo de software.

## Contacto

Desarrollado por LinkTIC
Email: contacto@linktic.com
