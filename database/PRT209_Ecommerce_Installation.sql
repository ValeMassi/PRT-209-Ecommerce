/*
    PRT-209 Ecommerce - Database installation script
    Database: SQL Server
    Scope: Database, tables, constraints, indexes and initial discount settings.

    Notes:
    - This script is idempotent for database objects: existing tables are not recreated.
    - Existing data is preserved.
    - The SQL Server login/user is intentionally provisioned separately.
    - Product column names preserve the existing Java/JPA mapping.
*/

USE master;
GO

IF DB_ID(N'PRT209_Ecommerce') IS NULL
BEGIN
    CREATE DATABASE PRT209_Ecommerce;
END;
GO

USE PRT209_Ecommerce;
GO

/* Products */
IF OBJECT_ID(N'dbo.products', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.products
    (
        id BIGINT IDENTITY(1,1) NOT NULL,
        activo BIT NOT NULL,
        descripcion VARCHAR(1000) NULL,
        fecha_registro DATETIME2(7) NOT NULL,
        nombre VARCHAR(150) NOT NULL,
        precio NUMERIC(18,2) NOT NULL,
        stock INT NOT NULL,
        fecha_actualizacion DATETIME2(7) NULL,
        CONSTRAINT PK_products PRIMARY KEY CLUSTERED (id)
    );
END;
GO

/* Customers */
IF OBJECT_ID(N'dbo.customers', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.customers
    (
        id BIGINT IDENTITY(1,1) NOT NULL,
        name VARCHAR(150) NOT NULL,
        document_number VARCHAR(30) NOT NULL,
        email VARCHAR(150) NULL,
        phone VARCHAR(30) NULL,
        active BIT NOT NULL CONSTRAINT DF_customers_active DEFAULT (1),
        created_at DATETIME2(7) NOT NULL CONSTRAINT DF_customers_created_at DEFAULT (GETDATE()),
        updated_at DATETIME2(7) NULL,
        CONSTRAINT PK_customers PRIMARY KEY CLUSTERED (id),
        CONSTRAINT UQ_customers_document_number UNIQUE (document_number)
    );
END;
GO

/* Discount settings */
IF OBJECT_ID(N'dbo.discount_settings', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.discount_settings
    (
        id INT NOT NULL,
        promotion_start_date DATE NULL,
        promotion_end_date DATE NULL,
        frequent_customer_order_threshold INT NOT NULL CONSTRAINT DF_discount_settings_threshold DEFAULT (5),
        CONSTRAINT PK_discount_settings PRIMARY KEY CLUSTERED (id),
        CONSTRAINT CK_discount_settings_id CHECK (id = 1),
        CONSTRAINT CK_discount_settings_dates CHECK
        (
            promotion_start_date IS NULL OR promotion_end_date IS NULL
            OR promotion_start_date <= promotion_end_date
        ),
        CONSTRAINT CK_discount_settings_threshold CHECK (frequent_customer_order_threshold > 0)
    );
END;
GO

IF NOT EXISTS (SELECT 1 FROM dbo.discount_settings WHERE id = 1)
BEGIN
    INSERT INTO dbo.discount_settings
        (id, promotion_start_date, promotion_end_date, frequent_customer_order_threshold)
    VALUES
        (1, '2026-12-18', '2026-12-31', 5);
END;
GO

/* Orders */
IF OBJECT_ID(N'dbo.orders', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.orders
    (
        id BIGINT IDENTITY(1,1) NOT NULL,
        customer_id BIGINT NOT NULL,
        subtotal DECIMAL(18,2) NOT NULL,
        discount_percentage DECIMAL(5,2) NOT NULL CONSTRAINT DF_orders_discount_percentage DEFAULT (0),
        discount_amount DECIMAL(18,2) NOT NULL CONSTRAINT DF_orders_discount_amount DEFAULT (0),
        total DECIMAL(18,2) NOT NULL,
        is_random_order BIT NOT NULL CONSTRAINT DF_orders_is_random_order DEFAULT (0),
        status VARCHAR(20) NOT NULL CONSTRAINT DF_orders_status DEFAULT ('COMPLETED'),
        created_at DATETIME2(7) NOT NULL CONSTRAINT DF_orders_created_at DEFAULT (GETDATE()),
        CONSTRAINT PK_orders PRIMARY KEY CLUSTERED (id),
        CONSTRAINT FK_orders_customers FOREIGN KEY (customer_id) REFERENCES dbo.customers(id),
        CONSTRAINT CK_orders_subtotal CHECK (subtotal >= 0),
        CONSTRAINT CK_orders_discount_percentage CHECK (discount_percentage BETWEEN 0 AND 100),
        CONSTRAINT CK_orders_discount_amount CHECK (discount_amount >= 0),
        CONSTRAINT CK_orders_total CHECK (total >= 0),
        CONSTRAINT CK_orders_status CHECK (status IN ('PENDING', 'COMPLETED', 'CANCELLED'))
    );
END;
GO

/* Order items */
IF OBJECT_ID(N'dbo.order_items', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.order_items
    (
        id BIGINT IDENTITY(1,1) NOT NULL,
        order_id BIGINT NOT NULL,
        product_id BIGINT NOT NULL,
        quantity INT NOT NULL,
        unit_price DECIMAL(18,2) NOT NULL,
        line_total DECIMAL(18,2) NOT NULL,
        CONSTRAINT PK_order_items PRIMARY KEY CLUSTERED (id),
        CONSTRAINT FK_order_items_orders FOREIGN KEY (order_id) REFERENCES dbo.orders(id),
        CONSTRAINT FK_order_items_products FOREIGN KEY (product_id) REFERENCES dbo.products(id),
        CONSTRAINT CK_order_items_quantity CHECK (quantity > 0),
        CONSTRAINT CK_order_items_unit_price CHECK (unit_price >= 0),
        CONSTRAINT CK_order_items_line_total CHECK (line_total >= 0)
    );
END;
GO

/* Inventory movements */
IF OBJECT_ID(N'dbo.inventory_movements', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.inventory_movements
    (
        id BIGINT IDENTITY(1,1) NOT NULL,
        producto_id BIGINT NOT NULL,
        tipo_movimiento VARCHAR(20) NOT NULL,
        cantidad INT NOT NULL,
        stock_anterior INT NOT NULL,
        stock_nuevo INT NOT NULL,
        motivo VARCHAR(500) NULL,
        fecha_registro DATETIME2(7) NOT NULL CONSTRAINT DF_inventory_movements_fecha DEFAULT (GETDATE()),
        CONSTRAINT PK_inventory_movements PRIMARY KEY CLUSTERED (id),
        CONSTRAINT FK_inventory_movements_products FOREIGN KEY (producto_id) REFERENCES dbo.products(id),
        CONSTRAINT CK_inventory_movements_tipo CHECK (tipo_movimiento IN ('ENTRY', 'EXIT', 'ADJUSTMENT')),
        CONSTRAINT CK_inventory_movements_cantidad CHECK
        (
            (tipo_movimiento IN ('ENTRY', 'EXIT') AND cantidad > 0)
            OR (tipo_movimiento = 'ADJUSTMENT' AND cantidad <> 0)
        )
    );
END;
GO

/* Users */
IF OBJECT_ID(N'dbo.users', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.users
    (
        id BIGINT IDENTITY(1,1) NOT NULL,
        name VARCHAR(150) NOT NULL,
        email VARCHAR(150) NOT NULL,
        password VARCHAR(255) NOT NULL,
        role VARCHAR(30) NOT NULL CONSTRAINT DF_users_role DEFAULT ('USER'),
        active BIT NOT NULL CONSTRAINT DF_users_active DEFAULT (1),
        created_at DATETIME2(7) NOT NULL CONSTRAINT DF_users_created_at DEFAULT (GETDATE()),
        updated_at DATETIME2(7) NULL,
        CONSTRAINT PK_users PRIMARY KEY CLUSTERED (id),
        CONSTRAINT UQ_users_email UNIQUE (email),
        CONSTRAINT CK_users_role CHECK (role IN ('ADMIN', 'USER'))
    );
END;
GO

/* Audit logs */
IF OBJECT_ID(N'dbo.audit_logs', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.audit_logs
    (
        id BIGINT IDENTITY(1,1) NOT NULL,
        username VARCHAR(150) NOT NULL,
        action VARCHAR(50) NOT NULL,
        entity_name VARCHAR(100) NOT NULL,
        details NVARCHAR(MAX) NULL,
        status VARCHAR(20) NOT NULL,
        error_message NVARCHAR(MAX) NULL,
        created_at DATETIME2(7) NOT NULL CONSTRAINT DF_audit_logs_created_at DEFAULT (GETDATE()),
        CONSTRAINT PK_audit_logs PRIMARY KEY CLUSTERED (id),
        CONSTRAINT CK_audit_logs_status CHECK (status IN ('SUCCESS', 'ERROR'))
    );

    CREATE INDEX IX_audit_logs_created_at ON dbo.audit_logs(created_at DESC);
    CREATE INDEX IX_audit_logs_entity_name ON dbo.audit_logs(entity_name);
END;
GO

/* Final verification */
SELECT name AS table_name
FROM sys.tables
WHERE schema_id = SCHEMA_ID(N'dbo')
  AND name IN
  (
      N'products', N'customers', N'discount_settings', N'orders',
      N'order_items', N'inventory_movements', N'users', N'audit_logs'
  )
ORDER BY name;

SELECT *
FROM dbo.discount_settings
WHERE id = 1;
GO
