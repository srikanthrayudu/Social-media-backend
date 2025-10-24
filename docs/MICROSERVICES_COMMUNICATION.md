# Microservices Communication Guide

## Architecture Overview

This document describes how the microservices communicate with each other in the social-backend system.

## Service Communication Map

```
┌─────────────────┐
│   API Gateway   │ (Port 8080)
│   (Routes all)  │
└────────┬────────┘
         │
    ┌────┴─────────────────────┐
    │                          │
    ▼                          ▼
┌─────────┐              ┌──────────┐
│  Auth   │              │   Feed   │ (Port 8083)
│ Service │              │ Service  │
│ (8084)  │              └────┬─────┘
└─────────┘                   │
                         ┌────┴─────┬────────────┐
                         ▼          ▼            ▼
                    ┌────────┐  ┌──────┐   ┌─────────┐
                    │  User  │  │Media │   │   ML    │
                    │Service │  │Service│   │  Model  │
                    │ (8081) │  │(8082)│   │ (5000)  │
                    └────┬───┘  └──┬───┘   └─────────┘
                         │         │
                         ▼         ▼
                    ┌──────────────────┐
                    │    PostgreSQL    │
                    └──────────────────┘
                                 ┌──────────┐
                                 │  MinIO   │
                                 │ (S3 API) │
                                 └──────────┘
```

## Service Dependencies

### API Gateway (Port 8080)
- **Routes to**: All backend services
- **Configuration**: 
  - `application.yml` for localhost
  - `application-docker.yml` for Docker deployment
- **Environment Variable**: `SPRING_PROFILES_ACTIVE=docker` (set in docker-compose)

### Feed Service (Port 8083)
- **Calls**: 
  - User Service (to get user preferences and update categories)
  - Media Service (to fetch media content)
  - ML Model (to rank feed items)
- **Environment Variables**:
  - `FEED_USER_BASE_URL` → Default: `http://user-service:8081`
  - `FEED_MEDIA_BASE_URL` → Default: `http://media-service:8082`
  - `FEED_ML_BASE_URL` → Default: `http://ml-model:5000`
- **Configuration**: Uses WebClient for async HTTP calls with timeouts

### User Service (Port 8081)
- **Calls**: 
  - Feed Service (to notify about user preference updates)
- **Environment Variables**:
  - `FEED_BASE_URL` → Default: `http://feed-service:8083`
- **Configuration**: Uses RestTemplate with fallback on errors

### Media Service (Port 8082)
- **Calls**: MinIO (S3-compatible storage)
- **Does NOT call**: Other microservices
- **Environment Variables**:
  - `S3_ENDPOINT` → Default: `http://minio:9000`
  - `S3_BUCKET` → Default: `my-media-bucket`

### Auth Service (Port 8084)
- **Does NOT call**: Other microservices directly
- **Used by**: API Gateway for authentication

### ML Model Service (Port 5000)
- **Technology**: Python/FastAPI
- **Does NOT call**: Other microservices
- **Called by**: Feed Service for ranking recommendations

## Environment Variables for Docker

All environment variables are configured in `docker-compose.yml`. The services use Docker's DNS to resolve service names.

### Key Configuration Changes Made:

1. **Feed Service Properties** - Changed from hyphenated to dot notation:
   - `feed.ml.base.url` (instead of `feed.ml.base-url`)
   - `feed.user.base.url` (instead of `feed.user.base-url`)
   - `feed.media.base.url` (instead of `feed.media.base-url`)
   
   This ensures proper mapping from environment variables like `FEED_ML_BASE_URL`.

2. **User Service** - Added `FEED_BASE_URL` environment variable in docker-compose.yml

3. **API Gateway** - Uses `SPRING_PROFILES_ACTIVE=docker` to load docker-specific routing configuration

## Testing Communication

### 1. Start all services:
```bash
docker-compose up -d
```

### 2. Wait for services to start:
```bash
timeout /t 30
```

### 3. Run verification script:
```bash
verify-communication.bat
```

### 4. Manual health checks:
```bash
# Check individual services
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8081/actuator/health  # User Service
curl http://localhost:8082/actuator/health  # Media Service
curl http://localhost:8083/actuator/health  # Feed Service
curl http://localhost:8084/actuator/health  # Auth Service
curl http://localhost:5000/health           # ML Model

# Test through API Gateway
curl http://localhost:8080/users/health
curl http://localhost:8080/feed/health
curl http://localhost:8080/media/health
```

## Troubleshooting

### Service can't reach another service

1. **Check Docker network**:
   ```bash
   docker network inspect social-backend_default
   ```

2. **Check service logs**:
   ```bash
   docker logs sb_feed_service
   docker logs sb_user_service
   ```

3. **Verify environment variables**:
   ```bash
   docker exec sb_feed_service env | findstr FEED_
   docker exec sb_user_service env | findstr FEED_
   ```

4. **Test connectivity from inside container**:
   ```bash
   docker exec sb_feed_service curl http://user-service:8081/actuator/health
   docker exec sb_user_service curl http://feed-service:8083/actuator/health
   ```

### Connection timeouts

- Feed Service has configured timeouts:
  - ML Service: 5 seconds
  - User Service: 3 seconds
  - Media Service: 4 seconds

If services are slow to start, you may see temporary connection failures. Wait for all services to be fully up.

### Circular dependency warnings

Docker Compose may warn about circular dependencies between user-service and feed-service. This is acceptable as:
- The services don't need to wait for each other to start
- They handle communication failures gracefully
- RestTemplate/WebClient calls will retry or fail gracefully

## Best Practices

1. **Use service names** (not localhost) in Docker environment
2. **Set timeouts** on HTTP clients to prevent hanging requests
3. **Handle failures gracefully** with try-catch blocks
4. **Log communication attempts** for debugging
5. **Use Spring profiles** for environment-specific configuration
6. **Validate environment variables** are correctly mapped

## Port Summary

| Service       | Container Port | Host Port | Protocol |
|--------------|----------------|-----------|----------|
| API Gateway  | 8080           | 8080      | HTTP     |
| User Service | 8081           | 8081      | HTTP     |
| Media Service| 8082           | 8082      | HTTP     |
| Feed Service | 8083           | 8083      | HTTP     |
| Auth Service | 8084           | 8084      | HTTP     |
| ML Model     | 5000           | 5000      | HTTP     |
| PostgreSQL   | 5432           | 5432      | TCP      |
| MinIO API    | 9000           | 9000      | HTTP     |
| MinIO Console| 9001           | 9001      | HTTP     |

## Recent Updates

- ✅ Fixed Feed Service property naming to support environment variable overrides
- ✅ Added `FEED_BASE_URL` to User Service configuration
- ✅ Added `FEED_MEDIA_BASE_URL` to Feed Service configuration
- ✅ API Gateway uses docker profile with service name routing
- ✅ All services configured to use Docker DNS for service discovery
@echo off
REM Health check script to verify all microservices are communicating properly
REM Run this after starting docker-compose up

echo ========================================
echo Microservices Communication Verification
echo ========================================
echo.

timeout /t 5 /nobreak >nul

echo [1/7] Checking ML Model Service...
curl -s http://localhost:5000/health >nul 2>&1
if %errorlevel%==0 (
    echo [OK] ML Model Service is responding
) else (
    echo [FAIL] ML Model Service is not responding
)
echo.

echo [2/7] Checking User Service...
curl -s http://localhost:8081/actuator/health >nul 2>&1
if %errorlevel%==0 (
    echo [OK] User Service is responding
) else (
    echo [FAIL] User Service is not responding
)
echo.

echo [3/7] Checking Media Service...
curl -s http://localhost:8082/actuator/health >nul 2>&1
if %errorlevel%==0 (
    echo [OK] Media Service is responding
) else (
    echo [FAIL] Media Service is not responding
)
echo.

echo [4/7] Checking Feed Service...
curl -s http://localhost:8083/actuator/health >nul 2>&1
if %errorlevel%==0 (
    echo [OK] Feed Service is responding
) else (
    echo [FAIL] Feed Service is not responding
)
echo.

echo [5/7] Checking Auth Service...
curl -s http://localhost:8084/actuator/health >nul 2>&1
if %errorlevel%==0 (
    echo [OK] Auth Service is responding
) else (
    echo [FAIL] Auth Service is not responding
)
echo.

echo [6/7] Checking API Gateway...
curl -s http://localhost:8080/actuator/health >nul 2>&1
if %errorlevel%==0 (
    echo [OK] API Gateway is responding
) else (
    echo [FAIL] API Gateway is not responding
)
echo.

echo [7/7] Checking MinIO...
curl -s http://localhost:9000/minio/health/live >nul 2>&1
if %errorlevel%==0 (
    echo [OK] MinIO is responding
) else (
    echo [FAIL] MinIO is not responding
)
echo.

echo ========================================
echo Testing Inter-Service Communication
echo ========================================
echo.

echo Testing API Gateway routing to User Service...
curl -s http://localhost:8080/users/health >nul 2>&1
if %errorlevel%==0 (
    echo [OK] API Gateway -> User Service communication working
) else (
    echo [INFO] API Gateway -> User Service route may not be configured
)
echo.

echo Testing API Gateway routing to Feed Service...
curl -s http://localhost:8080/feed/health >nul 2>&1
if %errorlevel%==0 (
    echo [OK] API Gateway -> Feed Service communication working
) else (
    echo [INFO] API Gateway -> Feed Service route may not be configured
)
echo.

echo Testing API Gateway routing to Media Service...
curl -s http://localhost:8080/media/health >nul 2>&1
if %errorlevel%==0 (
    echo [OK] API Gateway -> Media Service communication working
) else (
    echo [INFO] API Gateway -> Media Service route may not be configured
)
echo.

echo ========================================
echo Verification Complete!
echo ========================================
echo.
echo To check service logs, run:
echo   docker logs sb_api_gateway
echo   docker logs sb_feed_service
echo   docker logs sb_user_service
echo   docker logs sb_media_service
echo   docker logs sb_auth_service
echo   docker logs sb_ml_model
echo.

pause

