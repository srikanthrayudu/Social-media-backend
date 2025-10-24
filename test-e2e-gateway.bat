@echo off
REM End-to-End test: Generate content and view it through API Gateway

echo ==========================================
echo End-to-End Test via API Gateway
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

echo ==========================================
echo Step 1: Generate Content
echo ==========================================
echo.
cd content-generator-testing
call mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=gateway
cd ..

echo.
echo ==========================================
echo Step 2: View Generated Content
echo ==========================================
echo.
echo Waiting 3 seconds for content to be processed...
timeout /t 3 /nobreak >nul

cd content-viewer-testing
call mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=gateway
cd ..

echo.
echo ==========================================
echo End-to-End test completed
echo ==========================================
pause
@echo off
REM Test Content Generator through API Gateway

echo ==========================================
echo Content Generator - Testing via API Gateway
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
echo Checking if Media Service is accessible...
curl -s http://localhost:8082/actuator/health >nul 2>&1
if errorlevel 1 (
    echo [WARNING] Media Service might not be running on port 8082
    echo The test might fail
)
echo.

echo Starting Content Generator with gateway profile...
echo Configuration:
echo   - Route through: http://localhost:8080
echo   - Target path: /media/reels
echo.

cd content-generator-testing
call mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=gateway

echo.
echo Content Generator test completed
pause

