@echo off
echo ======================================
echo Docker Services Status
echo ======================================
echo.

docker-compose ps

echo.
echo ======================================
echo Service Health Checks
echo ======================================
echo.

echo Checking Eureka Server...
curl -s http://localhost:8761/actuator/health
echo.

echo Checking API Gateway...
curl -s http://localhost:8080/actuator/health
echo.

echo Checking Auth Service...
curl -s http://localhost:8084/actuator/health
echo.

echo Checking User Service...
curl -s http://localhost:8081/actuator/health
echo.

echo Checking Media Service...
curl -s http://localhost:8082/actuator/health
echo.

echo Checking Feed Service...
curl -s http://localhost:8083/actuator/health
echo.

echo Checking ML Model...
curl -s http://localhost:5000/health
echo.

echo Checking Redis...
docker exec redis redis-cli ping 2>nul || echo [ERROR] Redis not responding
echo.

echo Checking MinIO...
curl -s http://localhost:9000/minio/health/live 2>nul || echo [ERROR] MinIO not responding
echo.
@echo off
echo ======================================
echo Starting All Services with Docker
echo ======================================
echo.

echo Building and starting all services...
docker-compose up --build -d

echo.
echo ======================================
echo Services are starting up...
echo ======================================
echo.
echo Eureka Server: http://localhost:8761
echo API Gateway: http://localhost:8080
echo Auth Service: http://localhost:8084
echo User Service: http://localhost:8081
echo Media Service: http://localhost:8082
echo Feed Service: http://localhost:8083
echo ML Model: http://localhost:5000
echo.
echo PostgreSQL Auth DB: localhost:5432
echo PostgreSQL Media DB: localhost:5433
echo PostgreSQL User DB: localhost:5434
echo.
echo To view logs: docker-compose logs -f [service-name]
echo To stop all: docker-compose down
echo To view status: docker-compose ps
echo.

