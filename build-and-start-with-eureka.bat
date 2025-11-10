@echo off
REM Build and Start Services with Eureka Discovery

echo ========================================
echo Building Eureka Server
echo ========================================
cd eureka-server
call mvnw.cmd clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo Failed to build Eureka Server
    exit /b 1
)
cd ..

echo.
echo ========================================
echo Building API Gateway
echo ========================================
cd api-gateway
call mvnw.cmd clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo Failed to build API Gateway
    exit /b 1
)
cd ..

echo.
echo ========================================
echo Building User Service
echo ========================================
cd user-service
call mvnw.cmd clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo Failed to build User Service
    exit /b 1
)
cd ..

echo.
echo ========================================
echo Building Auth Service
echo ========================================
cd auth-service
call mvnw.cmd clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo Failed to build Auth Service
    exit /b 1
)
cd ..

echo.
echo ========================================
echo Building Media Service
echo ========================================
cd media-service
call mvnw.cmd clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo Failed to build Media Service
    exit /b 1
)
cd ..

echo.
echo ========================================
echo Building Feed Service
echo ========================================
cd feed-service
call mvnw.cmd clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo Failed to build Feed Service
    exit /b 1
)
cd ..

echo.
echo ========================================
echo Starting Docker Compose
echo ========================================
docker-compose up -d

echo.
echo ========================================
echo Services Starting...
echo ========================================
echo Eureka Server: http://localhost:8761
echo API Gateway:   http://localhost:8080
echo User Service:  http://localhost:8081
echo Media Service: http://localhost:8082
echo Feed Service:  http://localhost:8083
echo Auth Service:  http://localhost:8084
echo.
echo Eureka Dashboard: http://localhost:8761
echo.
echo Wait 30-60 seconds for all services to register with Eureka
echo.

pause

