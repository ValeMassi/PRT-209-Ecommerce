/*
    PROJECT: PRT-209 Ecommerce
    SCRIPT: Create application SQL Server login and database user.

    EXECUTION:
    1. Run in SQL Server Management Studio with an account authorized to
       create server logins and database users.
    2. If ecommerce_app does not exist, enter a strong password in
       @LoginPassword before execution.
    3. Use that same password as the DB_PASSWORD environment variable.
    4. If ecommerce_app already exists, leave @LoginPassword empty. This
       script does not change an existing login password.
    5. Runtime roles are db_datareader and db_datawriter. db_ddladmin is
       removed if it was previously assigned.
*/

USE [master];
GO

DECLARE @LoginName SYSNAME = N'ecommerce_app';
DECLARE @LoginPassword NVARCHAR(128) = N'';
DECLARE @Sql NVARCHAR(MAX);

IF NOT EXISTS (
    SELECT 1
    FROM sys.server_principals
    WHERE name = @LoginName
)
BEGIN
    IF NULLIF(LTRIM(RTRIM(@LoginPassword)), N'') IS NULL
    BEGIN
        RAISERROR(
            'Set @LoginPassword before creating the ecommerce_app login.',
            16,
            1
        );
        RETURN;
    END;

    SET @Sql =
        N'CREATE LOGIN ' + QUOTENAME(@LoginName) +
        N' WITH PASSWORD = ' + QUOTENAME(@LoginPassword, '''') +
        N', DEFAULT_DATABASE = [PRT209_Ecommerce]' +
        N', CHECK_POLICY = ON, CHECK_EXPIRATION = OFF;';

    EXEC sys.sp_executesql @Sql;
END;
GO

USE [PRT209_Ecommerce];
GO

IF SUSER_ID(N'ecommerce_app') IS NULL
BEGIN
    RAISERROR(
        'The server login ecommerce_app does not exist. Create it first.',
        16,
        1
    );
    RETURN;
END;

IF NOT EXISTS (
    SELECT 1
    FROM sys.database_principals
    WHERE name = N'ecommerce_app'
)
BEGIN
    CREATE USER [ecommerce_app] FOR LOGIN [ecommerce_app];
END;

IF IS_ROLEMEMBER(N'db_datareader', N'ecommerce_app') <> 1
BEGIN
    ALTER ROLE [db_datareader] ADD MEMBER [ecommerce_app];
END;

IF IS_ROLEMEMBER(N'db_datawriter', N'ecommerce_app') <> 1
BEGIN
    ALTER ROLE [db_datawriter] ADD MEMBER [ecommerce_app];
END;

IF IS_ROLEMEMBER(N'db_ddladmin', N'ecommerce_app') = 1
BEGIN
    ALTER ROLE [db_ddladmin] DROP MEMBER [ecommerce_app];
END;

/* Final verification */
SELECT
    member.name AS database_user,
    role.name AS database_role
FROM sys.database_role_members drm
INNER JOIN sys.database_principals role
    ON drm.role_principal_id = role.principal_id
INNER JOIN sys.database_principals member
    ON drm.member_principal_id = member.principal_id
WHERE member.name = N'ecommerce_app'
ORDER BY role.name;
GO
