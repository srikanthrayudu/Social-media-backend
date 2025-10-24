@echo off
REM Quick rebuild and restart script for microservices

echo ========================================
echo Microservices Rebuild and Restart
echo ========================================
echo.

echo This script will:
echo 1. Stop all running containers
echo 2. Rebuild images with updated dependencies
echo 3. Start all services
echo 4. Show logs
echo.

set /p continue="Continue? (Y/N): "
if /i not "%continue%"=="Y" goto :end

echo.
echo [Step 1/4] Stopping containers...
docker-compose down
if %errorlevel% neq 0 (
    echo [ERROR] Failed to stop containers
    goto :end
)
echo [OK] Containers stopped
echo.

echo [Step 2/4] Rebuilding images (this may take several minutes)...
docker-compose build
if %errorlevel% neq 0 (
    echo [ERROR] Build failed
    goto :end
)
echo [OK] Images rebuilt successfully
echo.

echo [Step 3/4] Starting services...
docker-compose up -d
if %errorlevel% neq 0 (
    echo [ERROR] Failed to start services
    goto :end
)
echo [OK] Services started
echo.

echo [Step 4/4] Waiting for services to be ready (30 seconds)...
timeout /t 30 /nobreak
echo.

echo ========================================
echo Service Status
echo ========================================
docker-compose ps
echo.

echo ========================================
echo Health Check Results
echo ========================================
echo.

echo Checking API Gateway...
curl -s http://localhost:8080/actuator/health 2>nul | findstr "status"
echo.

echo Checking User Service...
curl -s http://localhost:8081/actuator/health 2>nul | findstr "status"
echo.

echo Checking Media Service...
curl -s http://localhost:8082/actuator/health 2>nul | findstr "status"
echo.

echo Checking Feed Service...
curl -s http://localhost:8083/actuator/health 2>nul | findstr "status"
echo.

echo Checking Auth Service...
curl -s http://localhost:8084/actuator/health 2>nul | findstr "status"
echo.

echo Checking ML Model...
curl -s http://localhost:5000/health 2>nul | findstr "status"
echo.

echo ========================================
echo Setup Complete!
echo ========================================
echo.
echo Next steps:
echo 1. Run 'verify-communication.bat' for detailed testing
echo 2. Check logs with: docker-compose logs -f
echo 3. View service endpoints in MICROSERVICES_COMMUNICATION.md
echo.
echo To view logs for a specific service:
echo   docker logs sb_api_gateway
echo   docker logs sb_feed_service
echo   docker logs sb_user_service
echo   docker logs sb_media_service
echo   docker logs sb_auth_service
echo   docker logs sb_ml_model
echo.

:end
pause

