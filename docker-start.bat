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
echo MinIO Console: http://localhost:9001 (minioadmin/minioadmin)
echo MinIO API: http://localhost:9000
echo Redis: localhost:6379
echo.
echo PostgreSQL Auth DB: localhost:5432
echo PostgreSQL Media DB: localhost:5433
echo PostgreSQL User DB: localhost:5434
echo.
echo To view logs: docker-compose logs -f [service-name]
echo To stop all: docker-compose down
echo To view status: docker-compose ps
echo.

