# PRT-209 Ecommerce – Testing Documentation

## 1. Introduction

This document describes the automated testing strategy implemented for the PRT-209 Ecommerce application.

The backend test suite uses JUnit 5, Mockito and Spring Boot Test to validate service business logic, application behavior and context initialization.

The main objective is to verify that the implemented functionality behaves as expected under valid and invalid conditions.

## 2. Testing Technologies

| Technology | Purpose |
|---|---|
| JUnit 5 | Test execution and assertions |
| Mockito | Mocking dependencies and isolating business logic |
| Spring Boot Test | Application context integration testing |
| Maven Surefire | Automated test execution and reporting |

## 3. Test Project Structure

Automated tests are located in:

```text
backend/ecommerce-api/src/test/java/com/prt209/ecommerce/
```

The structure is:

```text
src/
└── test/
    └── java/
        └── com/prt209/ecommerce/
            ├── EcommerceApiApplicationTests.java
            └── servicestest/
                ├── CustomerServiceTest.java
                ├── InventoryServiceTest.java
                ├── OrderServiceTest.java
                └── ProductServiceTest.java
```

## 4. Testing Strategy

The project implements two types of automated tests.

### 4.1 Unit Tests

Service tests use Mockito to simulate repository dependencies.

This approach allows business logic to be tested independently without requiring database operations for each test scenario.

The tests use:

- `@ExtendWith(MockitoExtension.class)`
- `@Mock`
- `@InjectMocks`
- JUnit assertions.
- Mockito verification methods.

### 4.2 Application Context Test

`EcommerceApiApplicationTests` uses `@SpringBootTest` to verify that the Spring Boot application context can initialize successfully.

This test validates application configuration and context startup rather than an individual service business rule.

## 5. Test Classes and Coverage

The implemented test suite contains 59 automated tests.

| Test class | Number of tests | Main validation areas |
|---|---:|---|
| CustomerServiceTest | 17 | Customer operations and validation rules |
| InventoryServiceTest | 14 | Inventory movements, stock updates and validation |
| OrderServiceTest | 17 | Order creation, discounts, stock validation and order items |
| ProductServiceTest | 10 | Product CRUD operations and search filters |
| EcommerceApiApplicationTests | 1 | Spring Boot application context initialization |
| **Total** | **59** | |

## 6. Customer Service Tests

Class: `CustomerServiceTest`

The tests validate customer service behavior, including:

- Retrieving customer records.
- Retrieving a customer by identifier.
- Creating customers.
- Validating required customer information.
- Preventing duplicate document numbers.
- Updating customer information.
- Handling customers that do not exist.
- Deleting customers.

The purpose is to verify the customer management operations and their validation rules.

## 7. Inventory Service Tests

Class: `InventoryServiceTest`

The tests validate inventory operations, including:

- Registering entry movements.
- Registering exit movements.
- Applying positive adjustments.
- Applying negative adjustments.
- Updating product stock.
- Rejecting movements that would result in negative stock.
- Handling products that do not exist.
- Validating movement requests and quantities.
- Recording previous stock and resulting stock values.

These tests help ensure that inventory operations preserve the expected stock values.

## 8. Order Service Tests

Class: `OrderServiceTest`

The tests validate order creation and its business rules, including:

- Creating valid orders.
- Calculating order subtotals and totals.
- Applying the 10% promotional discount.
- Applying the 50% discount to random orders during the promotion period.
- Applying the additional 5% frequent customer discount.
- Combining applicable discounts.
- Validating customers and products.
- Rejecting inactive customers and products.
- Preventing orders with insufficient stock.
- Validating order items and quantities.
- Registering inventory exit movements.
- Updating product stock.

The order service tests verify the main business process and its transactional operations using mocked repository dependencies.

## 9. Product Service Tests

Class: `ProductServiceTest`

The tests validate product management operations, including:

- Retrieving all products.
- Searching products using filters.
- Searching without optional filters.
- Retrieving a product by identifier.
- Creating products.
- Updating products.
- Deleting products.
- Handling products that do not exist.

Search tests verify that the service builds and passes the expected search specification to the repository.

## 10. Application Context Test

Class: `EcommerceApiApplicationTests`

The test uses `@SpringBootTest` and verifies that the Spring Boot application context loads successfully.

This provides an additional integration-level
## 12. Frontend Tests

The Angular frontend uses the configured Angular unit test builder and Vitest.

The application test suite currently contains 2 tests in:

`frontend/src/app/app.spec.ts`

To execute the frontend tests on Windows PowerShell:

```powershell
cd frontend
npm.cmd test -- --watch=false
```

The locally verified execution completed with 2 tests passed and 0 failures.

## 13. Continuous Integration

GitHub Actions automatically executes the CI workflow defined in:

`.github/workflows/ci.yml`

The workflow contains two independent jobs:

| Job | Validation |
|---|---|
| Backend - Java 21 | Executes the four backend service unit test classes using Maven |
| Frontend - Angular | Installs dependencies, executes frontend tests and builds the Angular application |

The backend CI job executes the 58 unit tests distributed across CustomerServiceTest, InventoryServiceTest, OrderServiceTest and ProductServiceTest.

The Spring Boot application context test is documented separately because it requires the database environment.

The CI workflow was successfully executed on GitHub Actions with both jobs passing.
