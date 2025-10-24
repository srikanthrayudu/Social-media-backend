@echo off
REM Simple Docker Startup Script

echo ========================================
echo Starting Social Backend in Docker
echo ========================================
echo.

REM Check if Docker is running
echo [1/5] Checking Docker...
docker info >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Docker is not running!
    echo.
    echo Please start Docker Desktop:
    echo 1. Open Docker Desktop from Start Menu
    echo 2. Wait for Docker icon in system tray
    echo 3. Run this script again
    echo.
    pause
    exit /b 1
)
echo [OK] Docker is running
echo.

REM Check if docker-compose.yml exists
echo [2/5] Checking configuration...
if not exist docker-compose.yml (
    echo [ERROR] docker-compose.yml not found!
    echo Please run this script from the social-backend directory
    pause
    exit /b 1
)
echo [OK] Configuration found
echo.

REM Stop any running containers
echo [3/5] Stopping any running containers...
docker compose down >nul 2>&1
echo [OK] Cleaned up
echo.

REM Build all services
echo [4/5] Building services (this may take 5-10 minutes first time)...
echo This is the longest step - please be patient!
echo.
docker compose build
if %errorlevel% neq 0 (
    echo [ERROR] Build failed! Check the error messages above.
    pause
    exit /b 1
)
echo [OK] All services built successfully
echo.

REM Start all services
echo [5/5] Starting all services...
docker compose up -d
if %errorlevel% neq 0 (
    echo [ERROR] Failed to start services!
    pause
    exit /b 1
)
echo [OK] All services started
echo.

REM Wait for services to initialize
echo Waiting for services to initialize (30 seconds)...
timeout /t 30 /nobreak >nul
echo.

REM Show status
echo ========================================
echo Service Status
echo ========================================
docker compose ps
echo.

REM Quick health check
echo ========================================
echo Quick Health Check
echo ========================================
echo.

echo Checking PostgreSQL...
docker exec sb_postgres pg_isready -U postgres >nul 2>&1
if %errorlevel%==0 (
    echo [OK] PostgreSQL is ready
) else (
    echo [WARNING] PostgreSQL may still be starting
)

echo Checking API Gateway...
curl -s http://localhost:8080/actuator/health >nul 2>&1
if %errorlevel%==0 (
    echo [OK] API Gateway is responding
) else (
    echo [INFO] API Gateway may still be starting
)

echo Checking User Service...
curl -s http://localhost:8081/actuator/health >nul 2>&1
if %errorlevel%==0 (
    echo [OK] User Service is responding
) else (
    echo [INFO] User Service may still be starting
)

echo Checking Feed Service...
curl -s http://localhost:8083/actuator/health >nul 2>&1
if %errorlevel%==0 (
    echo [OK] Feed Service is responding
) else (
    echo [INFO] Feed Service may still be starting
)
echo.

echo ========================================
echo Startup Complete!
echo ========================================
echo.
echo Services are running at:
echo   API Gateway:    http://localhost:8080
echo   User Service:   http://localhost:8081
echo   Media Service:  http://localhost:8082
echo   Feed Service:   http://localhost:8083
echo   Auth Service:   http://localhost:8084
echo   ML Model:       http://localhost:5000
echo   MinIO Console:  http://localhost:9001
echo.
echo Databases:
echo   PostgreSQL:     localhost:5432 (postgres/postgres)
echo   Database name:  mediadb
echo.
echo Useful commands:
echo   View logs:      docker compose logs -f
echo   Stop all:       docker compose down
echo   Restart:        docker compose restart
echo.
echo Run these for detailed verification:
echo   verify-communication.bat
echo   verify-postgres.bat
echo.
echo See DOCKER_RUN_GUIDE.md for complete documentation.
echo.

pause

