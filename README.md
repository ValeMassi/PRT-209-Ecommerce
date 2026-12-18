# PRT-209 Ecommerce API

Backend REST para la gestión de un sistema de comercio electrónico, desarrollado como parte de la prueba técnica PRT-209.

## Tecnologías

- Java 21
- Spring Boot 4.2.0
- Spring Security
- JWT (JSON Web Token)
- Spring Data JPA
- SQL Server
- Maven

## Estructura del proyecto

```text
PRT-209-Ecommerce/
├── backend/
│   └── ecommerce-api/
│       ├── src/
│       │   └── main/
│       │       ├── java/
│       │       │   └── com/prt209/ecommerce/
│       │       │       ├── config/
│       │       │       ├── controller/
│       │       │       ├── dto/
│       │       │       ├── entity/
│       │       │       ├── exception/
│       │       │       ├── repository/
│       │       │       └── service/
│       │       └── resources/
│       │           └── application.properties
│       └── pom.xml
└── README.md
```

## Requisitos previos

- JDK 21 o superior.
- SQL Server.
- Visual Studio Code u otro IDE compatible con Java.
- Git.

## Configuración de base de datos

Crear la base de datos:

```sql
CREATE DATABASE PRT209_Ecommerce;
```

Configurar la conexión en `application.properties`:

```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=PRT209_Ecommerce;encrypt=true;trustServerCertificate=true
spring.datasource.username=ecommerce_app
spring.datasource.password=${DB_PASSWORD}
```

La base de datos debe tener previamente creadas las tablas requeridas por la aplicación: `products`, `customers`, `users`, `orders`, `order_items`, `inventory_movements`, `discount_settings` y `audit_logs`.

## Variables de entorno

La aplicación utiliza variables de entorno para proteger información sensible.

| Variable | Descripción |
|---|---|
| `DB_PASSWORD` | Contraseña del usuario de SQL Server. |
| `JWT_SECRET` | Clave secreta utilizada para firmar los tokens JWT. |

No se deben almacenar los valores reales de estas variables en el repositorio.

## Ejecución del proyecto

Desde la carpeta `backend/ecommerce-api`, ejecutar:

```powershell
.\mvnw.cmd spring-boot:run
```

La API estará disponible en:

```text
http://127.0.0.1:8080
```

## Compilación y empaquetado

Para compilar el proyecto:

```powershell
.\mvnw.cmd clean compile
```

Para generar el paquete:

```powershell
.\mvnw.cmd clean package -DskipTests
```

El archivo JAR se genera en la carpeta `target`.

## Autenticación y seguridad

La API utiliza autenticación basada en JWT.

Para acceder a los endpoints protegidos se debe enviar el token en el encabezado HTTP:

```http
Authorization: Bearer {token}
```

### Endpoints de autenticación

| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| POST | `/api/auth/register` | Registrar usuario | Público |
| POST | `/api/auth/login` | Iniciar sesión | Público |

Los roles disponibles son `ADMIN` y `USER`.

Las operaciones de administración de usuarios, auditoría y reportes requieren el rol `ADMIN`.

## Endpoints disponibles

### Health

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/health` | Verificar disponibilidad de la API |

### Productos

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/products` | Consultar productos |
| GET | `/api/products/{id}` | Consultar producto por ID |
| POST | `/api/products` | Crear producto |
| PUT | `/api/products/{id}` | Actualizar producto |
| DELETE | `/api/products/{id}` | Eliminar producto |

La consulta de productos permite filtros por nombre, precio mínimo, precio máximo, estado activo y disponibilidad de inventario.

Ejemplo:

```http
GET /api/products?name=laptop&minPrice=1000000&maxPrice=3000000&active=true&inStock=true
```

### Inventario

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/inventory/movements` | Registrar movimiento de inventario |
| GET | `/api/inventory/movements` | Consultar movimientos |
| GET | `/api/inventory/products/{productId}/movements` | Consultar movimientos de un producto |

Los movimientos permiten registrar entradas, salidas y ajustes de inventario.

### Clientes

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/customers` | Consultar clientes |
| GET | `/api/customers/{id}` | Consultar cliente por ID |
| POST | `/api/customers` | Crear cliente |
| PUT | `/api/customers/{id}` | Actualizar cliente |
| DELETE | `/api/customers/{id}` | Eliminar cliente |

### Órdenes

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/orders` | Crear orden |
| GET | `/api/orders` | Consultar órdenes |
| GET | `/api/orders/{id}` | Consultar orden por ID |
| GET | `/api/orders/customers/{customerId}` | Consultar órdenes de un cliente |

La creación de órdenes contempla validación de productos, disponibilidad de inventario, cálculo de descuentos y actualización automática del stock.

### Usuarios

Todos los endpoints de este módulo requieren rol `ADMIN`.

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/users` | Consultar usuarios |
| GET | `/api/users/{id}` | Consultar usuario por ID |
| PUT | `/api/users/{id}` | Actualizar usuario |
| DELETE | `/api/users/{id}` | Desactivar usuario |

Las contraseñas se almacenan utilizando BCrypt. La eliminación de usuarios se realiza mediante desactivación lógica.

### Auditoría

Los endpoints requieren rol `ADMIN`.

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/audit` | Consultar registros de auditoría |
| GET | `/api/audit/entity/{entityName}` | Consultar auditoría por entidad |
| GET | `/api/audit/user/{username}` | Consultar auditoría por usuario |

Se registran solicitudes HTTP, métodos, entidades, usuario asociado y resultado de la operación. No se almacenan contraseñas ni tokens.

### Reportes

Los endpoints requieren rol `ADMIN`.

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/reports/active-products` | Consultar productos activos |
| GET | `/api/reports/top-selling-products` | Consultar los 5 productos más vendidos |
| GET | `/api/reports/top-customers` | Consultar los 5 clientes más frecuentes |

## Reglas de descuentos

La aplicación contempla las siguientes reglas:

- **10 %:** descuento para órdenes normales registradas dentro del período promocional configurado.
- **50 %:** descuento para órdenes aleatorias registradas dentro del período promocional.
- **5 % adicional:** descuento para clientes frecuentes.

Las fechas de promoción y el umbral de órdenes para considerar un cliente frecuente se administran mediante la tabla `discount_settings`.

**Nota:** La implementación actual acumula los descuentos aplicables. El umbral de cliente frecuente se configura en la base de datos.

## Pruebas

Los endpoints fueron probados utilizando Bruno, verificando:

- Registro e inicio de sesión.
- Generación y validación de tokens JWT.
- Acceso a endpoints protegidos.
- Operaciones CRUD.
- Búsqueda avanzada de productos.
- Movimientos de inventario.
- Creación de órdenes y aplicación de descuentos.
- Administración de usuarios.
- Registros de auditoría.
- Reportes.

## Consideraciones

- La API utiliza SQL Server como motor de base de datos.
- La autenticación es stateless mediante JWT.
- Las operaciones administrativas están protegidas mediante autorización por roles.
- Las variables sensibles se administran mediante variables de entorno.
- El proyecto utiliza Maven Wrapper para facilitar su compilación y ejecución.