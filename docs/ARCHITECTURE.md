# PRT-209 Ecommerce – Architecture

## 1. Overview

PRT-209 Ecommerce is a web-based e-commerce solution developed using a REST API backend, an Angular frontend and Microsoft SQL Server as the database engine.

The application follows a layered architecture to separate responsibilities, improve maintainability and facilitate testing.

The main functional modules are:

- Authentication and user management.
- Product management.
- Customer management.
- Inventory management.
- Order management.
- Reporting.
- Audit logging.

## 2. High-Level Architecture

The solution is divided into three main components:

1. **Frontend:** Angular application responsible for the user interface and interaction with the backend.
2. **Backend:** Spring Boot REST API responsible for business rules, authentication, authorization and data processing.
3. **Database:** Microsoft SQL Server responsible for persistent data storage.

### Architecture flow

```text
+-----------------------------+
|       Angular Frontend      |
|                             |
| Components / Services       |
| Authentication / Routing    |
+--------------+--------------+
               |
               | HTTP / REST
               | JWT Bearer Token
               |
+--------------v--------------+
|       Spring Boot API       |
|                             |
| Controllers                 |
| Services                    |
| Repositories                |
| Entities / DTOs             |
| Security Configuration      |
+--------------+--------------+
               |
               | JPA / Hibernate
               |
+--------------v--------------+
|       SQL Server            |
|                             |
| Products                    |
| Customers                   |
| Orders                      |
| Inventory Movements         |
| Users                       |
| Audit Logs                  |
| Discount Settings           |
+-----------------------------+
```

## 3. Backend Architecture

The backend is developed with Java 21 and Spring Boot.

Its source code is organized into the following layers and packages.

### 3.1 Controllers

Package: `controller`

Controllers expose REST endpoints and receive HTTP requests from the frontend or external API clients.

Their responsibilities include:

- Receiving requests.
- Processing request parameters and DTOs.
- Calling the corresponding service.
- Returning HTTP responses.

### 3.2 Services

Package: `service`

The service layer contains the application's business logic.

Main responsibilities:

- Product and customer operations.
- Inventory movement processing.
- Order creation and calculations.
- Discount application.
- Stock validation and updates.
- Business rule enforcement.

Transactional operations are managed with Spring's `@Transactional` annotation.

### 3.3 Repositories

Package: `repository`

Repositories use Spring Data JPA to access SQL Server.

Their responsibilities include:

- Retrieving records.
- Creating and updating entities.
- Deleting or deactivating records.
- Executing queries and aggregations.

The product repository also provides pessimistic locking for inventory-sensitive operations to reduce concurrent stock update conflicts.

### 3.4 Entities

Package: `entity`

Entities represent the persistent domain model and map Java classes to database tables using Jakarta Persistence.

Examples include:

- Product
- Customer
- Order
- OrderItem
- InventoryMovement
- User
- AuditLog
- DiscountSettings

### 3.5 DTOs

Package: `dto`

Data Transfer Objects define the request and response structures exchanged through the API.

They help separate external API contracts from internal persistence entities.

### 3.6 Security Configuration

Package: `config`

Spring Security is configured to provide:

- JWT-based authentication.
- Stateless session management.
- Role-based authorization.
- Password encryption using BCrypt.
- Protection of administrative endpoints.

The supported roles are `ADMIN` and `USER`.

## 4. Frontend Architecture

The frontend is developed using Angular and TypeScript.

It uses Angular standalone components and separates interface components from communication services.

Main application areas include:

- Authentication.
- Dashboard.
- Products.
- Customers.
- Inventory.
- Orders.
- Reports.
- Users.

### Core components

**Authentication service**

Manages authentication operations and access token information.

**Authentication interceptor**

Reads the JWT stored in session storage and attaches the Bearer token to requests directed to the backend API.

**Application routes**

Defines frontend navigation and route configuration.

**Feature services**

Provide communication with the corresponding backend endpoints.

## 5. Database Architecture

The application uses Microsoft SQL Server.

The database is named `PRT209_Ecommerce` and contains the following main tables:

| Table | Responsibility |
|---|---|
| products | Product information and stock |
| customers | Customer information |
| users | Application users and roles |
| orders | Order header information |
| order_items | Products included in each order |
| inventory_movements | Inventory transaction history |
| discount_settings | Promotion and frequent customer configuration |
| audit_logs | Audit information |

Relationships are implemented through primary keys and foreign keys.

The database installation scripts are located in the `database` directory.

## 6. Authentication and Authorization Flow

The application uses JWT tokens for authentication.

The authentication process follows these steps:

1. The user submits login credentials.
2. The frontend sends the request to the authentication endpoint.
3. The backend validates the credentials.
4. The backend generates a JWT containing the user's identity and role.
5. The frontend stores the access token in session storage.
6. The authentication interceptor attaches the token to protected API requests.
7. Spring Security validates the token and evaluates the user's permissions.

Administrative operations are restricted to users with the `ADMIN` role.

## 7. Order and Inventory Processing

Order creation is handled by the `OrderService`.

The main processing flow is:

1. Validate the customer.
2. Validate the order items.
3. Retrieve products using pessimistic write locking.
4. Validate product availability and stock.
5. Calculate the order subtotal.
6. Evaluate applicable discounts.
7. Update product stock.
8. Register inventory exit movements.
9. Save the order and its items.
10. Return the order response.

The operation is transactional to maintain consistency between the order, inventory and movement records.

## 8. Discount Business Rules

The application supports the following discount conditions:

| Condition | Discount |
|---|---:|
| Normal order during the promotion period | 10% |
| Random order during the promotion period | 50% |
| Frequent customer | Additional 5% |

Promotion dates and the frequent customer order threshold are stored in `discount_settings`.

Applicable discounts are accumulated according to the implemented business rules.

## 9. Audit and Reporting

The audit module records relevant application operations, including the associated user, action, entity and operation result.

The reporting module provides information about:

- Active products.
- Top five selling products.
- Top five frequent customers.

Administrative report and audit endpoints require the `ADMIN` role.

## 10. Testing Architecture

Automated tests are implemented using:

- JUnit 5.
- Mockito.
- Spring Boot Test.

Service tests use mocked repository dependencies to validate business logic independently of the database.

The application also includes a Spring Boot context-loading test.

The test classes are located in:

`backend/ecommerce-api/src/test/java/com/prt209/ecommerce/servicestest/`

## 11. Project Structure

```text
PRT-209-Ecommerce/
|
+-- backend/
|   +-- ecommerce-api/
|       +-- src/
|       |   +-- main/
|       |   |   +-- java/com/prt209/ecommerce/
|       |   |       +-- config/
|       |   |       +-- controller/
|       |   |       +-- dto/
|       |   |       +-- entity/
|       |   |       +-- exception/
|       |   |       +-- repository/
|       |   |       +-- service/
|       |   +-- test/
|       +-- pom.xml
|
+-- frontend/
|   +-- src/
|       +-- app/
|           +-- auth/
|           +-- core/
|           +-- customers/
|           +-- inventory/
|           +-- orders/
|           +-- products/
|           +-- reports/
|           +-- users/
|
+-- database/
|   +-- PRT209_Ecommerce_Installation.sql
|   +-- PRT209_Ecommerce_CreateLogin.sql
|   +-- README.md
|
+-- docs/
|   +-- ARCHITECTURE.md
|   +-- INSTALLATION.md
|   +-- API.md
|   +-- TESTING.md
|
+-- README.md
```

## 12. Conclusion

The architecture separates presentation, business logic and data access responsibilities.

This structure supports maintainability, testability, security and future extension of the PRT-209 Ecommerce solution.