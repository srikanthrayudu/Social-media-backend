@echo off
echo ============================================
echo   Docker Services Status Check
echo ============================================
echo.
echo Checking Docker container status...
echo.
docker-compose ps
echo.
echo ============================================
echo   Service Health Checks
echo ============================================
echo.
echo Checking Eureka Server...
curl -s http://localhost:8761/actuator/health 2>nul
echo.
echo.
echo Checking API Gateway...
curl -s http://localhost:8080/actuator/health 2>nul
echo.
echo.
echo Checking Auth Service...
curl -s http://localhost:8084/actuator/health 2>nul
echo.
echo.
echo Checking User Service...
curl -s http://localhost:8081/actuator/health 2>nul
echo.
echo.
echo Checking Media Service...
curl -s http://localhost:8082/actuator/health 2>nul
echo.
echo.
echo Checking Feed Service...
curl -s http://localhost:8083/actuator/health 2>nul
echo.
echo.
echo ============================================
echo   Quick Links
echo ============================================
echo.
echo Eureka Dashboard: http://localhost:8761
echo API Gateway: http://localhost:8080
echo Auth Service: http://localhost:8084
echo User Service: http://localhost:8081
echo Media Service: http://localhost:8082
echo Feed Service: http://localhost:8083
echo MinIO Console: http://localhost:9001
echo.
pause

