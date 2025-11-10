@echo off
echo ====================================
echo Building All Services
echo ====================================
echo.

echo Building Eureka Server...
cd eureka-server
call mvnw.cmd clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Eureka Server build failed!
    pause
    exit /b 1
)
cd ..

echo.
echo Building API Gateway...
cd api-gateway
call mvnw.cmd clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: API Gateway build failed!
    pause
    exit /b 1
)
cd ..

echo.
echo Building Auth Service...
cd auth-service
call mvnw.cmd clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Auth Service build failed!
    pause
    exit /b 1
)
cd ..

echo.
echo Building User Service...
cd user-service
call mvnw.cmd clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: User Service build failed!
    pause
    exit /b 1
)
cd ..

echo.
echo Building Media Service...
cd media-service
call mvnw.cmd clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Media Service build failed!
    pause
    exit /b 1
)
cd ..

echo.
echo Building Feed Service...
cd feed-service
call mvnw.cmd clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Feed Service build failed!
    pause
    exit /b 1
)
cd ..

echo.
echo ====================================
echo All services built successfully!
echo ====================================
echo.
echo You can now run: start-all-services-local.bat
echo.
pause

