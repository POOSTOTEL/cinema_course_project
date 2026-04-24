#!/bin/bash
# Запускает SQL Server и создаёт базу cinema_db при первом старте
/opt/mssql/bin/sqlservr &
pid=$!

echo 'Waiting for SQL Server to accept connections...'
for i in $(seq 1 30); do
    /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P 'Strong!Passw0rd' -C \
        -Q 'SELECT 1' > /dev/null 2>&1 && break
    sleep 2
done

echo 'Creating cinema_db if not exists...'
/opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P 'Strong!Passw0rd' -C \
    -Q "IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = N'cinema_db') CREATE DATABASE cinema_db"

echo 'Database ready.'
wait $pid
