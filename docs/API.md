# PRT-209 Ecommerce – API Reference

## 1. Overview

The PRT-209 Ecommerce backend exposes REST endpoints developed with Java 21 and Spring Boot.

Base URL:

```text
http://localhost:8080
```

The API uses JSON for request and response payloads.

## 2. Authentication

Authentication is implemented using JSON Web Tokens (JWT).

### Authentication endpoints

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/api/auth/register` | Register a new user | Public |
| POST | `/api/auth/login` | Authenticate a user | Public |

Protected endpoints require the following HTTP header:

```http
Authorization: Bearer {access_token}
```

### Roles

| Role | Description |
|---|---|
| ADMIN | Access to administrative operations |
| USER | Access to authenticated user operations |

User registration assigns the `USER` role by default.

Administrative endpoints are protected using role-based authorization.

## 3. Health

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | `/api/health` | Check API availability | Public |

## 4. Products

Base endpoint: `/api/products`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/products` | Retrieve products |
| GET | `/api/products/{id}` | Retrieve a product by ID |
| POST | `/api/products` | Create a product |
| PUT | `/api/products/{id}` | Update a product |
| DELETE | `/api/products/{id}` | Delete a product |

### Search filters

The product listing supports the following optional query parameters:

| Parameter | Type | Description |
|---|---|---|
| name | String | Search by product name |
| minPrice | BigDecimal | Minimum price |
| maxPrice | BigDecimal | Maximum price |
| active | Boolean | Filter by active status |
| inStock | Boolean | Filter by stock availability |

Example:

```http
GET /api/products?name=laptop&minPrice=1000000&maxPrice=3000000&active=true&inStock=true
```

## 5. Customers

Base endpoint: `/api/customers`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/customers` | Retrieve customers |
| GET | `/api/customers/{id}` | Retrieve a customer by ID |
| POST | `/api/customers` | Create a customer |
| PUT | `/api/customers/{id}` | Update a customer |
| DELETE | `/api/customers/{id}` | Delete a customer |

Customer operations include validation of required fields and prevention of duplicate document numbers.

## 6. Inventory

Base endpoint: `/api/inventory`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/inventory/movements` | Register an inventory movement |
| GET | `/api/inventory/movements` | Retrieve inventory movements |
| GET | `/api/inventory/products/{productId}/movements` | Retrieve movements for a product |

Supported movement types:

- ENTRY
- EXIT
- ADJUSTMENT

Inventory movements update product stock and retain the previous and resulting stock values.

The service validates quantities and prevents stock from becoming negative.

## 7. Orders

Base endpoint: `/api/orders`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/orders` | Create an order |
| GET | `/api/orders` | Retrieve all orders |
| GET | `/api/orders/{id}` | Retrieve an order by ID |
| GET | `/api/orders/customers/{customerId}` | Retrieve orders by customer |

Order creation validates the customer, products, quantities and available stock.

The process calculates the subtotal, applicable discounts and final total. It also updates inventory and registers corresponding exit movements.

## 8. Users

Base endpoint: `/api/users`

All endpoints in this module require the `ADMIN` role.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/users` | Retrieve users |
| GET | `/api/users/{id}` | Retrieve a user by ID |
| PUT | `/api/users/{id}` | Update a user |
| DELETE | `/api/users/{id}` | Deactivate a user |

User passwords are stored using BCrypt hashing.

User deletion is implemented as logical deactivation.

## 9. Audit

Base endpoint: `/api/audit`

All endpoints in this module require the `ADMIN` role.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/audit` | Retrieve audit records |
| GET | `/api/audit/entity/{entityName}` | Retrieve records by entity |
| GET | `/api/audit/user/{username}` | Retrieve records by username |

Audit records contain information about application operations, including the associated user, action, entity, status and relevant details.

Sensitive information such as passwords and authentication tokens must not be stored in audit records.

## 10. Reports

Base endpoint: `/api/reports`

All endpoints in this module require the `ADMIN` role.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/reports/active-products` | Retrieve active products |
| GET | `/api/reports/top-selling-products` | Retrieve the five best-selling products |
| GET | `/api/reports/top-customers` | Retrieve the