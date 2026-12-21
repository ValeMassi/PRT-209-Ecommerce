
# PRT-209 Ecommerce

## 1. Descripción del proyecto

Sistema de comercio electrónico desarrollado como parte de la prueba técnica PRT-209.

La solución permite gestionar productos, clientes, inventario, órdenes de compra, usuarios, auditoría y reportes mediante una arquitectura con backend REST y frontend web.

## 2. Tecnologías utilizadas

### Backend
- Java 21
- Spring Boot 4.2.0
- Spring Security
- JWT (JSON Web Token)
- Spring Data JPA
- Hibernate
- Maven

### Frontend
- Angular
- TypeScript
- HTML5
- SCSS

### Base de datos
- Microsoft SQL Server

### Herramientas
- Visual Studio Code
- Git y GitHub
- Bruno
- SQL Server Management Studio

## 3. Arquitectura y estructura del proyecto

```text
PRT-209-Ecommerce/
│
├── backend/
│   └── ecommerce-api/
│       ├── src/
│       │   ├── main/
│       │   │   ├── java/com/prt209/ecommerce/
│       │   │   │   ├── config/
│       │   │   │   ├── controller/
│       │   │   │   ├── dto/
│       │   │   │   ├── entity/
│       │   │   │   ├── exception/
│       │   │   │   ├── repository/
│       │   │   │   └── service/
│       │   │   └── resources/
│       │   └── test/
│       │       └── java/com/prt209/ecommerce/
│       │           └── servicestest/
│       ├── mvnw
│       ├── mvnw.cmd
│       └── pom.xml
│
├── frontend/
│   └── ecommerce-frontend/
│
├── database/
│   ├── PRT209_Ecommerce_Installation.sql
│   ├── PRT209_Ecommerce_CreateLogin.sql
│   └── README.md
│
├── docs/
├── .github/
├── .gitignore
└── README.md
```

## 4. Requisitos previos

Para ejecutar el proyecto se requiere:

- JDK 21.
- Node.js y npm.
- Microsoft SQL Server.
- SQL Server Management Studio.
- Visual Studio Code o IDE compatible.
- Git.

## 5. Instalación de la base de datos

Los scripts de instalación se encuentran en la carpeta `database`.

### Paso 1. Crear la base de datos

Ejecutar en SQL Server Management Studio:

`database/PRT209_Ecommerce_Installation.sql`

Este script crea la estructura de la base de datos, incluyendo tablas, relaciones, restricciones y configuración inicial.

### Paso 2. Crear el usuario de conexión

Ejecutar:

`database/PRT209_Ecommerce_CreateLogin.sql`

Este script configura el login y el usuario `ecommerce_app`, asignando los permisos necesarios para la ejecución de la aplicación.

**Importante:** si el login todavía no existe, se debe establecer una contraseña en la variable `@LoginPassword` antes de ejecutar el script. La contraseña debe ser la misma configurada en la variable de entorno `DB_PASSWORD`.

El script no modifica la contraseña de un login que ya existe.

No se deben publicar contraseñas reales en el repositorio.

Para más detalles, consultar `database/README.md`.

## 6. Configuración del backend

Ubicación:

`backend/ecommerce-api/src/main/resources/application.properties`

Configuración de referencia:

```properties
spring.application.name=ecommerce-api

spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=PRT209_Ecommerce;encrypt=true;trustServerCertificate=true
spring.datasource.username=ecommerce_app
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.microsoft.sqlserver.jdbc.SQLServerDriver

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.database-platform=org.hibernate.dialect.SQLServerDialect
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

app.jwt.secret=${JWT_SECRET}
app.jwt.expiration-minutes=60
```

La aplicación utiliza `DB_PASSWORD` y `JWT_SECRET` como variables de entorno para proteger las credenciales y la clave de firma de los tokens.

Configurar ambas variables antes de iniciar el backend.

Ejemplo en PowerShell para la sesión actual:

```powershell
$env:DB_PASSWORD = "YOUR_DATABASE_PASSWORD"
$env:JWT_SECRET = "YOUR_BASE64_JWT_SECRET"
```

Utilizar valores seguros y no guardar las credenciales reales en archivos versionados.

## 7. Ejecución del backend

Abrir una terminal PowerShell en:

`backend/ecommerce-api`

Ejecutar:

```powershell
.\mvnw.cmd spring-boot:run
```

La API estará disponible en:

`http://localhost:8080`

## 8. Ejecución del frontend

Abrir otra terminal PowerShell en:

`frontend/ecommerce-frontend`

Instalar las dependencias:

```powershell
npm.cmd install
```

Iniciar la aplicación:

```powershell
npm.cmd start
```

El frontend estará disponible en:

`http://localhost:4200`

Mantener el backend y el frontend ejecutándose para utilizar la aplicación.

## 9. Funcionalidades implementadas

### Autenticación y usuarios
- Registro de usuarios.
- Inicio de sesión.
- Autenticación mediante JWT.
- Control de acceso basado en roles.
- Gestión administrativa de usuarios.
- Almacenamiento de contraseñas mediante BCrypt.

### Productos
- Crear productos.
- Consultar productos.
- Consultar productos por identificador.
- Actualizar productos.
- Eliminar productos.
- Búsqueda por nombre, rango de precios, estado y disponibilidad de inventario.

### Inventario
- Registrar entradas.
- Registrar salidas.
- Registrar ajustes.
- Consultar movimientos.
- Consultar movimientos por producto.
- Actualización automática de existencias.

### Clientes
- Crear clientes.
- Consultar clientes.
- Consultar clientes por identificador.
- Actualizar clientes.
- Eliminar clientes.
- Validación de documentos duplicados.

### Órdenes
- Crear órdenes.
- Consultar órdenes.
- Consultar órdenes por identificador.
- Consultar órdenes por cliente.
- Validar disponibilidad de productos.
- Actualizar inventario automáticamente.
- Registrar movimientos de salida asociados a las órdenes.

### Auditoría
- Registro de operaciones.
- Consulta de auditoría general.
- Consulta por entidad.
- Consulta por usuario.

### Reportes
- Productos activos.
- Cinco productos más vendidos.
- Cinco clientes más frecuentes.

## 10. Endpoints de la API

### Health

| Método | Endpoint |
|---|---|
| GET | `/api/health` |

### Autenticación

| Método | Endpoint |
|---|---|
| POST | `/api/auth/register` |
| POST | `/api/auth/login` |

### Productos

| Método | Endpoint |
|---|---|
| GET | `/api/products` |
| GET | `/api/products/{id}` |
| POST | `/api/products` |
| PUT | `/api/products/{id}` |
| DELETE | `/api/products/{id}` |

Filtros disponibles: `name`, `minPrice`, `maxPrice`, `active` e `inStock`.

### Inventario

| Método | Endpoint |
|---|---|
| POST | `/api/inventory/movements` |
| GET | `/api/inventory/movements` |
| GET | `/api/inventory/products/{productId}/movements` |

### Clientes

| Método | Endpoint |
|---|---|
| GET | `/api/customers` |
| GET | `/api/customers/{id}` |
| POST | `/api/customers` |
| PUT | `/api/customers/{id}` |
| DELETE | `/api/customers/{id}` |

### Órdenes

| Método | Endpoint |
|---|---|
| POST | `/api/orders` |
| GET | `/api/orders` |
| GET | `/api/orders/{id}` |
| GET | `/api/orders/customers/{customerId}` |

### Usuarios

| Método | Endpoint | Acceso |
|---|---|---|
| GET | `/api/users` | ADMIN |
| GET | `/api/users/{id}` | ADMIN |
| PUT | `/api/users/{id}` | ADMIN |
| DELETE | `/api/users/{id}` | ADMIN |

### Auditoría

| Método | Endpoint | Acceso |
|---|---|---|
| GET | `/api/audit` | ADMIN |
| GET | `/api/audit/entity/{entityName}` | ADMIN |
| GET | `/api/audit/user/{username}` | ADMIN |

### Reportes

| Método | Endpoint | Acceso |
|---|---|---|
| GET | `/api/reports/active-products` | ADMIN |
| GET | `/api/reports/top-selling-products` | ADMIN |
| GET | `/api/reports/top-customers` | ADMIN |

## 11. Reglas de negocio de descuentos

El sistema implementa las siguientes reglas:

- **10 %:** descuento para órdenes normales dentro del período promocional.
- **50 %:** descuento para órdenes aleatorias dentro del período promocional.
- **5 % adicional:** descuento para clientes frecuentes.

Las fechas promocionales y el umbral de órdenes para clientes frecuentes se configuran mediante la tabla `discount_settings`.

Los descuentos aplicables se acumulan según las condiciones de la orden y del cliente.

## 12. Seguridad

La API implementa:

- Autenticación stateless mediante JWT.
- Contraseñas protegidas con BCrypt.
- Autorización basada en roles `ADMIN` y `USER`.
- Protección de endpoints administrativos.
- Variables de entorno para credenciales y secretos.
- Control de acceso mediante Spring Security.

Los endpoints protegidos requieren el encabezado:

```http
Authorization: Bearer {token}
```

## 13. Pruebas

El proyecto cuenta con pruebas automatizadas utilizando JUnit 5 y Mockito.

Para ejecutar todas las pruebas, abrir una terminal en `backend/ecommerce-api` y ejecutar:

```powershell
.\mvnw.cmd clean test
```

### Cobertura de pruebas implementadas

| Clase de prueba | Pruebas |
|---|---:|
| CustomerServiceTest | 17 |
| InventoryServiceTest | 14 |
| OrderServiceTest | 17 |
| ProductServiceTest | 10 |
| EcommerceApiApplicationTests | 1 |
| **Total** | **59** |

Las pruebas validan operaciones CRUD, reglas de negocio, descuentos, manejo de errores, movimientos de inventario y carga del contexto de Spring Boot.

Última ejecución registrada:

- Pruebas ejecutadas: 59.
- Fallidas: 0.
- Errores: 0.
- Omitidas: 0.

## 14. Compilación y empaquetado

Desde `backend/ecommerce-api`:

Compilar:

```powershell
.\mvnw.cmd clean compile
```

Generar el paquete:

```powershell
.\mvnw.cmd clean package
```

El archivo JAR se genera dentro de la carpeta `target`.

## 15. Control de versiones

El proyecto utiliza Git para el control de versiones y GitHub como repositorio remoto.

Repositorio:

https://github.com/ValeMassi/PRT-209-Ecommerce

## 16. Consideraciones finales

- La base de datos utiliza Microsoft SQL Server.
- Hibernate valida el esquema existente mediante `ddl-auto=validate`.
- Las credenciales se administran mediante variables de entorno.
- El backend y frontend se ejecutan de manera independiente.
- La API utiliza JWT para la autenticación y autorización.
- Las pruebas automatizadas permiten validar los principales servicios y reglas de negocio.

## 17. Docker

The project includes Dockerfiles for the backend and frontend, together with a Docker Compose configuration.

To start the application using Docker, configure `DB_PASSWORD` and `JWT_SECRET` environment variables and execute from the repository root:

```powershell
docker compose up --build -d
```

The frontend is available at `http://localhost:4200`.

The backend communicates with SQL Server through the Docker network and the host connection `host.docker.internal`.

To stop the containers:

```powershell
docker compose down
```

## 18. Continuous Integration

GitHub Actions is configured in `.github/workflows/ci.yml`.

The pipeline validates:

- Backend unit tests using Java 21 and Maven.
- Frontend unit tests using Angular and Vitest.
- Frontend production build.

Both CI jobs have successfully completed.

See `docs/TESTING.md` for additional testing information.

## 19. Additional Documentation

Detailed technical documentation is available in the `docs` directory:

- `docs/API.md`: API documentation.
- `docs/ARCHITECTURE.md`: Application architecture.
- `docs/INSTALLATION.md`: Installation and execution instructions, including Docker.
- `docs/TESTING.md`: Automated testing and CI documentation.
