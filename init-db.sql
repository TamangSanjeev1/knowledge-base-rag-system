-- Run this once after MSSQL starts if the database doesn't auto-create:
-- docker exec -it kb-mssql-1 /opt/mssql-tools/bin/sqlcmd -S localhost -U sa -P "YourStrong@Passw0rd" -Q "CREATE DATABASE knowledgebase"
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'knowledgebase')
BEGIN
    CREATE DATABASE knowledgebase;
END
GO
