@echo off
REM Quick verification script to check if API Gateway setup is working

echo ==========================================
echo API Gateway Testing Setup Verification
echo ==========================================
echo.

echo [1/5] Checking if API Gateway is running...
curl -s http://localhost:8080/actuator/health >nul 2>&1
if errorlevel 1 (
    echo ❌ API Gateway is NOT running on port 8080
    echo    Start it with: cd api-gateway ^&^& mvnw spring-boot:run
) else (
    echo ✓ API Gateway is running on port 8080
)
echo.

echo [2/5] Checking if Media Service is running...
curl -s http://localhost:8082/actuator/health >nul 2>&1
if errorlevel 1 (
    echo ❌ Media Service is NOT running on port 8082
) else (
    echo ✓ Media Service is running on port 8082
)
echo.

echo [3/5] Checking if Feed Service is running...
curl -s http://localhost:8083/actuator/health >nul 2>&1
if errorlevel 1 (
    echo ❌ Feed Service is NOT running on port 8083
) else (
    echo ✓ Feed Service is running on port 8083
)
echo.

echo [4/5] Testing API Gateway route to Media Service...
curl -s http://localhost:8080/media/actuator/health >nul 2>&1
if errorlevel 1 (
    echo ❌ Cannot reach Media Service through API Gateway
) else (
    echo ✓ Media Service accessible through API Gateway
)
echo.

echo [5/5] Testing API Gateway route to Feed Service...
curl -s "http://localhost:8080/feed?userId=test&count=1" >nul 2>&1
if errorlevel 1 (
    echo ⚠ Feed Service may not be fully accessible (expected if no auth)
) else (
    echo ✓ Feed Service accessible through API Gateway
)
echo.

echo ==========================================
echo Configuration Files Check
echo ==========================================
echo.

if exist "content-generator-testing\src\main\resources\application-gateway.properties" (
    echo ✓ content-generator-testing gateway profile exists
) else (
    echo ❌ content-generator-testing gateway profile MISSING
)

if exist "content-viewer-testing\src\main\resources\application-gateway.properties" (
    echo ✓ content-viewer-testing gateway profile exists
) else (
    echo ❌ content-viewer-testing gateway profile MISSING
)

if exist "test-generator-gateway.bat" (
    echo ✓ test-generator-gateway.bat exists
) else (
    echo ❌ test-generator-gateway.bat MISSING
)

if exist "test-viewer-gateway.bat" (
    echo ✓ test-viewer-gateway.bat exists
) else (
    echo ❌ test-viewer-gateway.bat MISSING
)

if exist "test-e2e-gateway.bat" (
    echo ✓ test-e2e-gateway.bat exists
) else (
    echo ❌ test-e2e-gateway.bat MISSING
)

if exist "TESTING_SERVICES_GATEWAY_GUIDE.md" (
    echo ✓ TESTING_SERVICES_GATEWAY_GUIDE.md exists
) else (
    echo ❌ TESTING_SERVICES_GATEWAY_GUIDE.md MISSING
)

echo.
echo ==========================================
echo Summary
echo ==========================================
echo.
echo If all services are running and routes are working:
echo   - Run: test-generator-gateway.bat
echo   - Run: test-viewer-gateway.bat
echo   - Or run: test-e2e-gateway.bat
echo.
echo If services are not running:
echo   - Start all services: docker-compose up -d
echo   - Or start individually: cd [service] ^&^& mvnw spring-boot:run
echo.
echo For detailed guide: TESTING_SERVICES_GATEWAY_GUIDE.md
echo.
pause

