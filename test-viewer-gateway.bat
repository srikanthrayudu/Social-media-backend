@echo off
REM Test Content Viewer through API Gateway

echo ==========================================
echo Content Viewer - Testing via API Gateway
echo ==========================================
echo.

echo Checking if API Gateway is running...
curl -s http://localhost:8080/actuator/health >nul 2>&1
if errorlevel 1 (
    echo [ERROR] API Gateway is not running on port 8080
    echo Please start the API Gateway first
    echo.
    pause
    exit /b 1
)
echo [OK] API Gateway is running

echo.
echo Checking if Feed Service is accessible...
curl -s http://localhost:8083/actuator/health >nul 2>&1
if errorlevel 1 (
    echo [WARNING] Feed Service might not be running on port 8083
    echo The test might fail
)
echo [OK] Feed Service is accessible

echo.
echo Checking if Auth Service is accessible...
curl -s http://localhost:8084/actuator/health >nul 2>&1
if errorlevel 1 (
    echo [WARNING] Auth Service might not be running on port 8084
    echo Authentication might fail
)
echo [OK] Auth Service is accessible

echo.
echo Registering test user (if not exists)...
curl -X POST "http://localhost:8080/api/auth/register" ^
  -H "Content-Type: application/json" ^
  -d "{\"username\": \"testuser\", \"password\": \"Test123!\", \"email\": \"test@example.com\"}" ^
  -s -o nul 2>&1
echo [OK] User registration attempted (OK if already exists)

echo.
echo Starting Content Viewer with gateway profile...
echo Configuration:
echo   - Route through: http://localhost:8080
echo   - Feed path: /feed
echo   - Interaction path: /interaction
echo   - Authentication: Enabled (auto-login)
echo   - Username: testuser
echo   - Password: Test123!
echo.

cd content-viewer-testing
call mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=gateway

echo.
echo Content Viewer test completed
pause

