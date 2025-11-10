@echo off
echo ======================================
echo Docker Setup Validation
echo ======================================
echo.

echo Checking if Docker is running...
docker --version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Docker is not installed or not running
    echo Please install Docker Desktop and ensure it's running
    exit /b 1
)
echo [OK] Docker is installed

echo.
echo Checking if docker-compose is available...
docker-compose --version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] docker-compose is not available
    exit /b 1
)
echo [OK] docker-compose is available

echo.
echo ======================================
echo Checking Required Files
echo ======================================
echo.

set "missing_files="

if not exist "docker-compose.yml" (
    echo [ERROR] docker-compose.yml not found
    set "missing_files=1"
) else (
    echo [OK] docker-compose.yml exists
)

if not exist "eureka-server\Dockerfile" (
    echo [ERROR] eureka-server\Dockerfile not found
    set "missing_files=1"
) else (
    echo [OK] eureka-server\Dockerfile exists
)

if not exist "api-gateway\Dockerfile" (
    echo [ERROR] api-gateway\Dockerfile not found
    set "missing_files=1"
) else (
    echo [OK] api-gateway\Dockerfile exists
)

if not exist "auth-service\Dockerfile" (
    echo [ERROR] auth-service\Dockerfile not found
    set "missing_files=1"
) else (
    echo [OK] auth-service\Dockerfile exists
)

if not exist "user-service\Dockerfile" (
    echo [ERROR] user-service\Dockerfile not found
    set "missing_files=1"
) else (
    echo [OK] user-service\Dockerfile exists
)

if not exist "media-service\Dockerfile" (
    echo [ERROR] media-service\Dockerfile not found
    set "missing_files=1"
) else (
    echo [OK] media-service\Dockerfile exists
)

if not exist "feed-service\Dockerfile" (
    echo [ERROR] feed-service\Dockerfile not found
    set "missing_files=1"
) else (
    echo [OK] feed-service\Dockerfile exists
)

if not exist "ml-model\Dockerfile" (
    echo [ERROR] ml-model\Dockerfile not found
    set "missing_files=1"
) else (
    echo [OK] ml-model\Dockerfile exists
)

if not exist "ml-model\requirements.txt" (
    echo [ERROR] ml-model\requirements.txt not found
    set "missing_files=1"
) else (
    echo [OK] ml-model\requirements.txt exists
)

echo.
echo ======================================
echo Checking Configuration Files
echo ======================================
echo.

if not exist "eureka-server\src\main\resources\application-docker.yml" (
    echo [ERROR] eureka-server docker config not found
    set "missing_files=1"
) else (
    echo [OK] eureka-server\src\main\resources\application-docker.yml exists
)

if not exist "api-gateway\src\main\resources\application-docker.yml" (
    echo [ERROR] api-gateway docker config not found
    set "missing_files=1"
) else (
    echo [OK] api-gateway\src\main\resources\application-docker.yml exists
)

if not exist "auth-service\src\main\resources\application-docker.properties" (
    echo [ERROR] auth-service docker config not found
    set "missing_files=1"
) else (
    echo [OK] auth-service\src\main\resources\application-docker.properties exists
)

if not exist "user-service\src\main\resources\application-docker.properties" (
    echo [ERROR] user-service docker config not found
    set "missing_files=1"
) else (
    echo [OK] user-service\src\main\resources\application-docker.properties exists
)

if not exist "media-service\src\main\resources\application-docker.properties" (
    echo [ERROR] media-service docker config not found
    set "missing_files=1"
) else (
    echo [OK] media-service\src\main\resources\application-docker.properties exists
)

if not exist "feed-service\src\main\resources\application-docker.properties" (
    echo [ERROR] feed-service docker config not found
    set "missing_files=1"
) else (
    echo [OK] feed-service\src\main\resources\application-docker.properties exists
)

echo.
echo ======================================
echo Checking Ports Availability
echo ======================================
echo.

echo Checking port availability...
netstat -ano | findstr ":8080 :8081 :8082 :8083 :8084 :8761 :5000 :5432 :5433 :5434 :6379 :9000 :9001" >nul 2>&1
if %errorlevel% equ 0 (
    echo [WARNING] Some ports are already in use:
    netstat -ano | findstr ":8080 :8081 :8082 :8083 :8084 :8761 :5000 :5432 :5433 :5434 :6379 :9000 :9001"
    echo You may need to stop services using these ports
) else (
    echo [OK] All required ports appear to be available
)

echo.
echo ======================================
echo Validation Summary
echo ======================================
echo.

if defined missing_files (
    echo [ERROR] Some required files are missing
    echo Please ensure all files are created correctly
    exit /b 1
) else (
    echo [SUCCESS] All required files are present!
    echo.
    echo You can now start the services with:
    echo   docker-start.bat
    echo.
    echo Or manually with:
    echo   docker-compose up --build -d
    echo.
)

pause

