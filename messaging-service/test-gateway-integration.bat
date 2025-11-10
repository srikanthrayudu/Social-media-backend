@echo off
echo ========================================
echo Testing Messaging Service via API Gateway
echo ========================================
echo.

echo Prerequisites:
echo - Eureka Server running on port 8761
echo - API Gateway running on port 8080
echo - Messaging Service running on port 8087
echo - MongoDB and Redis running
echo.
pause

echo.
echo ========================================
echo Test 1: Checking Eureka Registration
echo ========================================
curl -s http://localhost:8761/eureka/apps/MESSAGING-SERVICE
if %ERRORLEVEL% EQU 0 (
    echo ✅ Eureka connection successful
) else (
    echo ❌ Cannot connect to Eureka
)
echo.

echo ========================================
echo Test 2: Health Check via Gateway
echo ========================================
curl -X GET http://localhost:8080/api/health
if %ERRORLEVEL% EQU 0 (
    echo ✅ Health check via gateway successful
) else (
    echo ❌ Gateway health check failed
)
echo.

echo ========================================
echo Test 3: Health Check Direct
echo ========================================
curl -X GET http://localhost:8087/api/health
if %ERRORLEVEL% EQU 0 (
    echo ✅ Direct health check successful
) else (
    echo ❌ Direct health check failed
)
echo.

echo ========================================
echo Test 4: Create Conversation via Gateway
echo ========================================
curl -X POST http://localhost:8080/api/conversations ^
  -H "Content-Type: application/json" ^
  -H "X-User-Id: testuser1" ^
  -d "{\"type\":\"ONE_TO_ONE\",\"participantIds\":[\"testuser2\"]}"
echo.
if %ERRORLEVEL% EQU 0 (
    echo ✅ Create conversation via gateway successful
) else (
    echo ❌ Create conversation failed
)
echo.

echo ========================================
echo Test 5: Get Conversations via Gateway
echo ========================================
curl -X GET http://localhost:8080/api/conversations ^
  -H "X-User-Id: testuser1"
echo.
if %ERRORLEVEL% EQU 0 (
    echo ✅ Get conversations via gateway successful
) else (
    echo ❌ Get conversations failed
)
echo.

echo ========================================
echo Integration Test Complete!
echo ========================================
echo.
echo Check the output above for any errors.
echo All tests should return JSON responses.
echo.
echo Next steps:
echo 1. Import Postman collection and update base URL to http://localhost:8080
echo 2. Test WebSocket connection through gateway
echo 3. Review GATEWAY_INTEGRATION.md for more details
echo.
pause

