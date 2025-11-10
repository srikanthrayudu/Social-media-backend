@echo off
REM PostgreSQL Connection Verification Script

echo ========================================
echo PostgreSQL Database Connection Test
echo ========================================
echo.

echo This script verifies that all microservices
echo are properly configured to connect to PostgreSQL.
echo.

echo Step 1: Checking PostgreSQL Container
echo ----------------------------------------
docker ps --filter "name=sb_postgres" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}" 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Docker is not running or postgres container not found
    echo Please run: docker-compose up -d postgres
    goto :end
)
echo.

echo Step 2: Testing PostgreSQL Connection
echo ----------------------------------------
echo Testing direct connection to PostgreSQL...
docker exec sb_postgres psql -U postgres -d mediadb -c "\dt" 2>nul
if %errorlevel%==0 (
    echo [OK] PostgreSQL is running and accessible
    echo [OK] Database 'mediadb' exists
) else (
    echo [WARNING] Could not list tables (database may be empty)
    docker exec sb_postgres psql -U postgres -d mediadb -c "SELECT version();" 2>nul
    if %errorlevel%==0 (
        echo [OK] But PostgreSQL connection works
    ) else (
        echo [ERROR] PostgreSQL connection failed
    )
)
echo.

echo Step 3: Checking Service Database Configuration
echo ----------------------------------------

echo Checking user-service environment...
docker exec sb_user_service env 2>nul | findstr "SPRING_DATASOURCE" >nul 2>&1
if %errorlevel%==0 (
    echo [OK] User Service database environment configured
    docker exec sb_user_service env | findstr "SPRING_DATASOURCE_URL"
) else (
    echo [WARNING] User Service may not be running
)
echo.

echo Checking media-service environment...
docker exec sb_media_service env 2>nul | findstr "SPRING_DATASOURCE" >nul 2>&1
if %errorlevel%==0 (
    echo [OK] Media Service database environment configured
    docker exec sb_media_service env | findstr "SPRING_DATASOURCE_URL"
) else (
    echo [WARNING] Media Service may not be running
)
echo.

echo Checking auth-service environment...
docker exec sb_auth_service env 2>nul | findstr "SPRING_DATASOURCE" >nul 2>&1
if %errorlevel%==0 (
    echo [OK] Auth Service database environment configured
    docker exec sb_auth_service env | findstr "SPRING_DATASOURCE_URL"
) else (
    echo [WARNING] Auth Service may not be running
)
echo.

echo Step 4: Checking Database Connections from Services
echo ----------------------------------------

echo Testing from user-service container...
docker exec sb_user_service sh -c "nc -zv postgres 5432" 2>nul
if %errorlevel%==0 (
    echo [OK] User Service can reach PostgreSQL
) else (
    echo [INFO] netcat not available, trying ping...
    docker exec sb_user_service ping -c 1 postgres >nul 2>&1
    if %errorlevel%==0 (
        echo [OK] User Service can reach postgres host
    ) else (
        echo [WARNING] Could not verify connection
    )
)
echo.

echo Testing from media-service container...
docker exec sb_media_service sh -c "nc -zv postgres 5432" 2>nul
if %errorlevel%==0 (
    echo [OK] Media Service can reach PostgreSQL
) else (
    echo [INFO] netcat not available, trying ping...
    docker exec sb_media_service ping -c 1 postgres >nul 2>&1
    if %errorlevel%==0 (
        echo [OK] Media Service can reach postgres host
    ) else (
        echo [WARNING] Could not verify connection
    )
)
echo.

echo Testing from auth-service container...
docker exec sb_auth_service sh -c "nc -zv postgres 5432" 2>nul
if %errorlevel%==0 (
    echo [OK] Auth Service can reach PostgreSQL
) else (
    echo [INFO] netcat not available, trying ping...
    docker exec sb_auth_service ping -c 1 postgres >nul 2>&1
    if %errorlevel%==0 (
        echo [OK] Auth Service can reach postgres host
    ) else (
        echo [WARNING] Could not verify connection
    )
)
echo.

echo Step 5: Checking Service Logs for Database Connection
echo ----------------------------------------
echo Checking user-service logs...
docker logs sb_user_service 2>&1 | findstr /I "HikariPool.*started" >nul 2>&1
if %errorlevel%==0 (
    echo [OK] User Service database connection pool started
) else (
    docker logs sb_user_service 2>&1 | findstr /I "database.*connection" | findstr /V "error" >nul 2>&1
    if %errorlevel%==0 (
        echo [INFO] User Service has database-related logs
    ) else (
        echo [WARNING] No database connection confirmation found
    )
)

docker logs sb_user_service 2>&1 | findstr /I "error.*connection.*refused\|SQLException" >nul 2>&1
if %errorlevel%==0 (
    echo [ERROR] User Service has database connection errors!
    echo Check logs: docker logs sb_user_service
) else (
    echo [OK] No database connection errors found
)
echo.

echo Checking media-service logs...
docker logs sb_media_service 2>&1 | findstr /I "HikariPool.*started" >nul 2>&1
if %errorlevel%==0 (
    echo [OK] Media Service database connection pool started
) else (
    docker logs sb_media_service 2>&1 | findstr /I "database.*connection" | findstr /V "error" >nul 2>&1
    if %errorlevel%==0 (
        echo [INFO] Media Service has database-related logs
    ) else (
        echo [WARNING] No database connection confirmation found
    )
)

docker logs sb_media_service 2>&1 | findstr /I "error.*connection.*refused\|SQLException" >nul 2>&1
if %errorlevel%==0 (
    echo [ERROR] Media Service has database connection errors!
    echo Check logs: docker logs sb_media_service
) else (
    echo [OK] No database connection errors found
)
echo.

echo Checking auth-service logs...
docker logs sb_auth_service 2>&1 | findstr /I "HikariPool.*started" >nul 2>&1
if %errorlevel%==0 (
    echo [OK] Auth Service database connection pool started
) else (
    docker logs sb_auth_service 2>&1 | findstr /I "database.*connection" | findstr /V "error" >nul 2>&1
    if %errorlevel%==0 (
        echo [INFO] Auth Service has database-related logs
    ) else (
        echo [WARNING] No database connection confirmation found
    )
)

docker logs sb_auth_service 2>&1 | findstr /I "error.*connection.*refused\|SQLException" >nul 2>&1
if %errorlevel%==0 (
    echo [ERROR] Auth Service has database connection errors!
    echo Check logs: docker logs sb_auth_service
) else (
    echo [OK] No database connection errors found
)
echo.

echo Step 6: Listing Database Tables
echo ----------------------------------------
echo Tables in mediadb database:
docker exec sb_postgres psql -U postgres -d mediadb -c "\dt" 2>nul
echo.

echo ========================================
echo PostgreSQL Connection Test Complete
echo ========================================
echo.
echo To view detailed logs:
echo   docker logs sb_user_service
echo   docker logs sb_media_service
echo   docker logs sb_auth_service
echo.
echo To connect to PostgreSQL directly:
echo   docker exec -it sb_postgres psql -U postgres -d mediadb
echo.
echo To check all tables:
echo   docker exec sb_postgres psql -U postgres -d mediadb -c "\dt"
echo.

:end
pause

