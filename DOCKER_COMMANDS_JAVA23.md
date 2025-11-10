# Docker Commands - Java 23 Deployment

## Current Build Status

The Docker images are being rebuilt with Java 23. You can monitor progress with these commands.

## Monitor Build Progress

```cmd
# Check if build process is still running
docker ps -a

# View build logs (if running in background)
docker-compose build --no-cache

# Check images being created
docker images | findstr social-backend
```

## Once Build Completes

### Start All Services
```cmd
docker-compose up -d
```

### Check Service Status
```cmd
docker-compose ps
```

### View Logs
```cmd
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f eureka-server
docker-compose logs -f api-gateway
docker-compose logs -f auth-service
docker-compose logs -f user-service
docker-compose logs -f media-service
docker-compose logs -f feed-service
docker-compose logs -f ml-model
```

### Verify Java Version in Containers
```cmd
docker exec eureka-server java -version
docker exec api-gateway java -version
docker exec auth-service java -version
```

### Health Checks
```cmd
# Eureka Dashboard
start http://localhost:8761

# API Gateway
curl http://localhost:8080/actuator/health

# Auth Service
curl http://localhost:8084/actuator/health

# User Service
curl http://localhost:8081/actuator/health

# Media Service  
curl http://localhost:8082/actuator/health

# Feed Service
curl http://localhost:8083/actuator/health
```

## Service URLs

| Service | URL | Purpose |
|---------|-----|---------|
| Eureka Dashboard | http://localhost:8761 | Service Registry UI |
| API Gateway | http://localhost:8080 | Main Entry Point |
| Auth Service | http://localhost:8084 | Authentication |
| User Service | http://localhost:8081 | User Management |
| Media Service | http://localhost:8082 | Media Storage |
| Feed Service | http://localhost:8083 | Social Feed |
| ML Model | http://localhost:5000 | ML Recommendations |
| MinIO Console | http://localhost:9001 | Object Storage UI |

## Troubleshooting

### Build Failed
```cmd
# Check build logs
docker-compose build 2>&1 | more

# Clean everything and rebuild
docker-compose down -v
docker system prune -a
docker-compose build --no-cache
```

### Service Won't Start
```cmd
# Check logs for specific service
docker-compose logs service-name

# Restart specific service
docker-compose restart service-name

# Remove and recreate
docker-compose stop service-name
docker-compose rm -f service-name
docker-compose up -d service-name
```

### Port Already in Use
```cmd
# Check what's using the port (e.g., 8080)
netstat -ano | findstr :8080

# Stop the process using the port
taskkill /PID <process-id> /F
```

## Stop and Clean Up

```cmd
# Stop all services
docker-compose down

# Stop and remove volumes (data will be lost)
docker-compose down -v

# Stop and remove everything including images
docker-compose down -v --rmi all
```

## Quick Reference

### Full Restart
```cmd
docker-compose down
docker-compose up -d
docker-compose ps
```

### Rebuild Single Service
```cmd
docker-compose stop user-service
docker-compose build --no-cache user-service
docker-compose up -d user-service
```

### Database Access
```cmd
# Connect to PostgreSQL (auth database)
docker exec -it postgres-auth psql -U postgres -d authdb

# Connect to Redis
docker exec -it redis redis-cli

# Access MinIO
# Open browser: http://localhost:9001
# Username: minioadmin
# Password: minioadmin
```

## Status Verification Script

Create a file `check-docker-status.bat`:

```batch
@echo off
echo Checking Docker Services...
echo.
docker-compose ps
echo.
echo Checking Java Versions...
docker exec eureka-server java -version 2>&1 | findstr "version"
docker exec api-gateway java -version 2>&1 | findstr "version"
echo.
echo Checking Health Endpoints...
curl -s http://localhost:8761/actuator/health | findstr "status"
curl -s http://localhost:8080/actuator/health | findstr "status"
pause
```

---

**Note**: All services now use **Java 23** for improved performance and latest features.

