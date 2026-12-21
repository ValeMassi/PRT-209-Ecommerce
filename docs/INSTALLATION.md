# PRT-209 Ecommerce – Installation Guide

## 1. Introduction

This document describes the steps required to install, configure and execute the PRT-209 Ecommerce application.

The solution consists of an Angular frontend, a Spring Boot backend and a Microsoft SQL Server database.

## 2. Prerequisites

Install the following tools before starting:

| Tool | Requirement |
|---|---|
| Java JDK | 21 |
| Node.js | 22 or compatible version |
| npm | Included with Node.js |
| Microsoft SQL Server | Database engine |
| SQL Server Management Studio | Database administration |
| Git | Source code management |
| Visual Studio Code | Development environment |

## 3. Clone the Repository

Clone the repository from GitHub:

```powershell
git clone https://github.com/ValeMassi/PRT-209-Ecommerce.git
cd PRT-209-Ecommerce
```

## 4. Database Installation

The database scripts are located in the `database` directory.

### 4.1 Create the Database

Open SQL Server Management Studio and execute:

`database/PRT209_Ecommerce_Installation.sql`

This script creates the database structure and its initial configuration.

The database includes:

- Products.
- Customers.
- Users.
- Orders.
- Order items.
- Inventory movements.
- Discount settings.
- Audit logs.

### 4.2 Configure the Application Database User

Execute:

`database/PRT209_Ecommerce_CreateLogin.sql`

Before execution, review the `@LoginPassword` variable.

If the `ecommerce_app` login does not exist, assign a secure password:

```sql
DECLARE @LoginPassword NVARCHAR(128) = N'YOUR_SECURE_PASSWORD';
```

If the login already exists, its password is not modified by the script.

The configured password must match the `DB_PASSWORD` environment variable used by the backend.

The script creates the database user when necessary and assigns the `db_datareader` and `db_datawriter` roles.

Run both database scripts with an account that has the required SQL Server administrative permissions.

## 5. Backend Configuration

Navigate to:

`backend/ecommerce-api`

The backend configuration is located in:

`src/main/resources/application.properties`

Reference configuration:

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

### 5.1 Environment Variables

The application requires two environment variables:

| Variable | Description |
|---|---|
| DB_PASSWORD | Password of the SQL Server application login |
| JWT_SECRET | Secret used to sign JWT tokens |

For a temporary PowerShell session, configure them as follows:

```powershell
$env:DB_PASSWORD = "YOUR_DATABASE_PASSWORD"
$env:JWT_SECRET = "YOUR_BASE64_JWT_SECRET"
```

The JWT secret must be a secure Base64-encoded value with sufficient length for the configured HS256 signing algorithm.

Do not commit real passwords or JWT secrets to the repository.

### 5.2 Run the Backend

From the `backend/ecommerce-api` directory:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend will be available at:

`http://localhost:8080`

The database must be running and accessible before starting the application.

## 6. Frontend Installation

Open a separate terminal and navigate to:

`frontend`

Install dependencies:

```powershell
npm.cmd install
```

Start the Angular application:

```powershell
npm.cmd start -- --proxy-config proxy.conf.json
```

The frontend will be available at:

`http://localhost:4200`

## 7. Running the Complete Application

To use the complete system, keep both processes running:

| Component | Command | Address |
|---|---|---|
| Backend | `.\mvnw.cmd spring-boot:run` | `http://localhost:8080` |
| Frontend | `npm.cmd start -- --proxy-config proxy.conf.json` | `http://localhost:4200` |

Open the frontend address in a web browser.

## 8. Running Automated Tests

Navigate to:

`backend/ecommerce-api`

Execute:

```powershell
.\mvnw.cmd clean test
```

The command compiles the backend and executes the automated test suite.

The project includes tests for:

- CustomerService.
- InventoryService.
- OrderService.
- ProductService.
- Spring Boot application context loading.

The latest verified execution completed with 59 tests, 0 failures, 0 errors and 0 skipped tests.

## 9. Building the Frontend

Navigate to:

`frontend`

Execute:

```powershell
npm.cmd run build
```

The generated production files are placed in:

`frontend/dist/ecommerce-frontend`

## 10. Building the Backend

Navigate to:

`backend/ecommerce-api`

Execute:

```powershell
.\mvnw.cmd clean package
```

The generated JAR package is placed in the `target` directory.

## 11. Troubleshooting

### Database connection error

Verify that:

- SQL Server is running.
- The database `PRT209_Ecommerce` exists.
- The `ecommerce_app` login exists.
- The login has access to the database.
- `DB_PASSWORD` matches the login password.
- The SQL Server connection settings are correct.

### JWT configuration error

Verify that `JWT_SECRET` is configured and contains a valid Base64-encoded secret with sufficient length.

### Frontend cannot communicate with backend

Verify that:

- The backend is running on port 8080.
- The frontend is running on port 4200.
- The backend CORS configuration allows `http://localhost:4200`.
- Protected requests include a valid Bearer token.

### Maven execution error

Verify the Java installation and confirm that JDK 21 is available.

### npm execution error on PowerShell

If PowerShell blocks npm scripts, use the Windows command wrapper:

```powershell
npm.cmd install
npm.cmd start
npm.cmd run build
```

## 12. Security Considerations

- Never commit database passwords.
- Never commit JWT signing secrets.
- Use environment variables for sensitive configuration.
- Use secure credentials for the SQL Server application login.
- Keep application dependencies updated.

## 13. Conclusion

Following these instructions allows developers and evaluators to configure the database, start the backend and frontend, and execute the automated test suite of the PRT-209 Ecommerce application.
## 14. Docker Deployment

Docker Desktop must be installed and running.

Configure the required environment variables in PowerShell:

```powershell
$env:DB_PASSWORD = "YOUR_DATABASE_PASSWORD"
$env:JWT_SECRET = "YOUR_BASE64_JWT_SECRET"
```

Make sure SQL Server is running and the database `PRT209_Ecommerce` is available.

From the project root, build and start the containers:

```powershell
docker compose up --build -d
```

Check container status:

```powershell
docker compose ps
```

Access the application:

- Frontend: http://localhost:4200
- Backend: available internally through the Docker network.

Stop the containers:

```powershell
docker compose down
```

View backend logs:

```powershell
docker compose logs --tail=100 backend
```

The backend connects to the SQL Server host through `host.docker.internal`.
