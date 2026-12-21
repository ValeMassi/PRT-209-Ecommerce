# PRT-209 Ecommerce — Database setup

This folder contains the SQL Server scripts required to prepare the database and configure the application database account.

## Requirements

- Microsoft SQL Server (Database Engine).
- SQL Server Management Studio (SSMS) or another SQL Server client.
- An administrative SQL Server account for database and login provisioning.

## Scripts

| File | Purpose |
|---|---|
| `scripts/PRT209_Ecommerce_Installation.sql` | Creates `PRT209_Ecommerce`, the eight application tables, constraints, indexes, foreign keys, and the initial discount configuration. Existing tables are not recreated. |
| `scripts/PRT209_Ecommerce_CreateLogin.sql` | Creates the `ecommerce_app` server login when it does not exist, creates its database user, and assigns runtime database roles. |

## Installation order

1. Open `PRT209_Ecommerce_Installation.sql` in SSMS and execute it using an account with permission to create databases and tables.
2. Open `PRT209_Ecommerce_CreateLogin.sql` in SSMS and execute it using an account with permission to create server logins and database users.
3. Verify that the login/user `ecommerce_app` exists and that its database roles are `db_datareader` and `db_datawriter`.
4. Configure the backend environment variables before starting Spring Boot.

## Login password configuration

The login script intentionally leaves the password variable empty:

```sql
DECLARE @LoginPassword NVARCHAR(128) = N'';
```

- **If `ecommerce_app` does not exist:** enter a strong password in `@LoginPassword` before running the script. Use the same value for the backend `DB_PASSWORD` environment variable.
- **If `ecommerce_app` already exists:** leave `@LoginPassword` empty. The script does not change the password of an existing login.
- Never commit a real password to the repository or include it in screenshots, documentation, or source control.

The script grants `db_datareader` and `db_datawriter`, which provide the normal data read/write permissions used by the application. It removes `db_ddladmin` if that role was previously assigned. The application is configured with `spring.jpa.hibernate.ddl-auto=validate`, so it validates the schema rather than creating or altering tables at runtime.

## Backend environment variables

The backend `application.properties` expects these environment variables:

- `DB_PASSWORD`: password for the SQL Server login `ecommerce_app`.
- `JWT_SECRET`: Base64-encoded secret used to sign and validate JWT tokens. Keep it outside source control.

The datasource configuration uses database `PRT209_Ecommerce` on `localhost:1433`. Adjust the JDBC URL for a different SQL Server host or instance.

## Database objects

The installation script provisions these tables:

- `products`
- `customers`
- `discount_settings`
- `orders`
- `order_items`
- `inventory_movements`
- `users`
- `audit_logs`

It also creates the foreign-key relationships between orders/customers, order items/orders/products, and inventory movements/products.

## Notes

- Run the installation script before the login script.
- The installation script inserts the initial `discount_settings` row only when `id = 1` does not already exist. Its current configured promotion dates are `2026-12-18` through `2026-12-31`, and the frequent-customer threshold is 5 completed orders including the order being created, as implemented by the application service.
- The scripts are intended for SQL Server. They should be tested against a clean database before being used in another environment.
