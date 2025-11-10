@echo off
echo ====================================
echo Checking Service Status
echo ====================================
echo.

echo Checking if services are running on their ports...
echo.

echo Eureka Server (8761):
netstat -ano | findstr :8761 | findstr LISTENING
if %ERRORLEVEL% EQU 0 (echo - RUNNING) else (echo - NOT RUNNING)

echo.
echo API Gateway (8080):
netstat -ano | findstr :8080 | findstr LISTENING
if %ERRORLEVEL% EQU 0 (echo - RUNNING) else (echo - NOT RUNNING)

echo.
echo User Service (8081):
netstat -ano | findstr :8081 | findstr LISTENING
if %ERRORLEVEL% EQU 0 (echo - RUNNING) else (echo - NOT RUNNING)

echo.
echo Media Service (8082):
netstat -ano | findstr :8082 | findstr LISTENING
if %ERRORLEVEL% EQU 0 (echo - RUNNING) else (echo - NOT RUNNING)

echo.
echo Feed Service (8083):
netstat -ano | findstr :8083 | findstr LISTENING
if %ERRORLEVEL% EQU 0 (echo - RUNNING) else (echo - NOT RUNNING)

echo.
echo Auth Service (8084):
netstat -ano | findstr :8084 | findstr LISTENING
if %ERRORLEVEL% EQU 0 (echo - RUNNING) else (echo - NOT RUNNING)


echo.
echo ML Model (5000):
netstat -ano | findstr :5000 | findstr LISTENING
if %ERRORLEVEL% EQU 0 (echo - RUNNING) else (echo - NOT RUNNING)

echo.
echo ====================================
echo Database Services Status
echo ====================================
echo.

echo PostgreSQL Auth (5432):
netstat -ano | findstr :5432 | findstr LISTENING
if %ERRORLEVEL% EQU 0 (echo - RUNNING) else (echo - NOT RUNNING)

echo.
echo PostgreSQL Media (5433):
netstat -ano | findstr :5433 | findstr LISTENING
if %ERRORLEVEL% EQU 0 (echo - RUNNING) else (echo - NOT RUNNING)

echo.
echo PostgreSQL User (5434):
netstat -ano | findstr :5434 | findstr LISTENING
if %ERRORLEVEL% EQU 0 (echo - RUNNING) else (echo - NOT RUNNING)

echo.
echo Redis (6379):
netstat -ano | findstr :6379 | findstr LISTENING
if %ERRORLEVEL% EQU 0 (echo - RUNNING) else (echo - NOT RUNNING)

echo.
echo MinIO (9000-9001):
netstat -ano | findstr :9000 | findstr LISTENING
if %ERRORLEVEL% EQU 0 (echo - RUNNING) else (echo - NOT RUNNING)

echo.
pause

