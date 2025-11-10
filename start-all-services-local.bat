@echo off
echo ====================================
echo Starting Social Media Backend Services
echo ====================================
echo.

echo Step 1: Starting Eureka Server...
start "Eureka Server" cmd /k "cd eureka-server && java -jar target\eureka-server-0.0.1-SNAPSHOT.jar"
echo Waiting 30 seconds for Eureka Server to start...
timeout /t 30 /nobreak

echo.
echo Step 2: Starting Auth Service...
start "Auth Service" cmd /k "cd auth-service && java -jar target\auth-service-0.0.1-SNAPSHOT.jar"
timeout /t 5 /nobreak

echo.
echo Step 3: Starting User Service...
start "User Service" cmd /k "cd user-service && java -jar target\user-service-0.0.1-SNAPSHOT.jar"
timeout /t 5 /nobreak

echo.
echo Step 4: Starting Media Service...
start "Media Service" cmd /k "cd media-service && java -jar target\media-service-0.0.1-SNAPSHOT.jar"
timeout /t 5 /nobreak

echo.
echo Step 5: Starting Feed Service...
start "Feed Service" cmd /k "cd feed-service && java -jar target\feed-service-0.0.1-SNAPSHOT.jar"
timeout /t 5 /nobreak

echo.
echo Step 6: Starting API Gateway...
start "API Gateway" cmd /k "cd api-gateway && java -jar target\api-gateway-0.0.1-SNAPSHOT.jar"
timeout /t 5 /nobreak

echo.
echo Step 7: Starting ML Model Service...
start "ML Model" cmd /k "cd ml-model && python main.py"

echo.
echo ====================================
echo All services started!
echo ====================================
echo.
echo Services will be available at:
echo - Eureka Server: http://localhost:8761
echo - API Gateway: http://localhost:8080
echo - Auth Service: http://localhost:8084
echo - User Service: http://localhost:8081
echo - Media Service: http://localhost:8082
echo - Feed Service: http://localhost:8083
echo - ML Model: http://localhost:5000
echo.
echo Press any key to exit...
pause

