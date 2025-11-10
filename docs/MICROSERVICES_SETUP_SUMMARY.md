# Microservices Communication Setup - Summary

## Changes Made

### 1. Fixed Feed Service Configuration ✅
**Problem**: Environment variables weren't being read correctly due to property name mismatch.

**Solution**:
- Changed property names from hyphenated to dot notation:
  - `feed.ml.base-url` → `feed.ml.base.url`
  - `feed.user.base-url` → `feed.user.base.url`
  - `feed.media.base-url` → `feed.media.base.url`
- Updated `WebClientConfig.java` to match new property names
- These now properly map from environment variables:
  - `FEED_ML_BASE_URL`
  - `FEED_USER_BASE_URL`
  - `FEED_MEDIA_BASE_URL`

**Files Modified**:
- `feed-service/src/main/resources/application.properties`
- `feed-service/src/main/java/com/pm/feedservice/infrastructure/config/WebClientConfig.java`

### 2. Enhanced Docker Compose Configuration ✅
**Additions**:
- Added `FEED_BASE_URL` to user-service (for notifying feed-service)
- Added `FEED_MEDIA_BASE_URL` to feed-service (for fetching media)
- Added `media-service` to feed-service dependencies

**File Modified**:
- `docker-compose.yml`

### 3. Added Health Monitoring ✅
**Problem**: Not all services had health endpoints for monitoring.

**Solution**: Added Spring Boot Actuator to:
- feed-service
- auth-service
- api-gateway

Also added actuator configuration to:
- user-service (already had dependency)

**Configuration Added**:
```properties
management.endpoints.web.exposure.include=health,info
management.endpoint.health.show-details=always
management.endpoint.health.probes.enabled=true
```

**Files Modified**:
- `feed-service/pom.xml`
- `feed-service/src/main/resources/application.properties`
- `auth-service/pom.xml`
- `auth-service/src/main/resources/application.properties`
- `api-gateway/pom.xml`
- `api-gateway/src/main/resources/application.yml`
- `api-gateway/src/main/resources/application-docker.yml`
- `user-service/src/main/resources/application.properties`

### 4. Created Verification Tools ✅
**Created**:
- `verify-communication.bat` - Automated health check script
- `MICROSERVICES_COMMUNICATION.md` - Comprehensive documentation

## Service Communication Matrix

| From Service | To Service | Purpose | Configuration |
|-------------|-----------|---------|---------------|
| API Gateway | All Services | Routing | `application-docker.yml` |
| Feed Service | User Service | Get user preferences | `FEED_USER_BASE_URL` |
| Feed Service | Media Service | Fetch media content | `FEED_MEDIA_BASE_URL` |
| Feed Service | ML Model | Rank feed items | `FEED_ML_BASE_URL` |
| User Service | Feed Service | Notify preference changes | `FEED_BASE_URL` |
| Media Service | MinIO | Store/retrieve media | `S3_ENDPOINT` |

## How to Verify Communication

### Option 1: Automated Script
```bash
# Start services
docker-compose up -d

# Wait for services to be ready
timeout /t 30

# Run verification
verify-communication.bat
```

### Option 2: Manual Testing
```bash
# Check all service health endpoints
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8081/actuator/health  # User Service
curl http://localhost:8082/actuator/health  # Media Service
curl http://localhost:8083/actuator/health  # Feed Service
curl http://localhost:8084/actuator/health  # Auth Service
curl http://localhost:5000/health           # ML Model
```

### Option 3: Check Environment Variables
```bash
# Verify feed-service configuration
docker exec sb_feed_service env | findstr FEED_

# Expected output:
# FEED_ML_BASE_URL=http://ml-model:5000
# FEED_USER_BASE_URL=http://user-service:8081
# FEED_MEDIA_BASE_URL=http://media-service:8082

# Verify user-service configuration
docker exec sb_user_service env | findstr FEED_

# Expected output:
# FEED_BASE_URL=http://feed-service:8083
```

### Option 4: Test Inter-Service Communication
```bash
# Test from inside containers
docker exec sb_feed_service curl -s http://user-service:8081/actuator/health
docker exec sb_feed_service curl -s http://media-service:8082/actuator/health
docker exec sb_feed_service curl -s http://ml-model:5000/health
docker exec sb_user_service curl -s http://feed-service:8083/actuator/health
```

## Rebuild Instructions

Since we modified pom.xml files, you need to rebuild the images:

```bash
# Stop existing containers
docker-compose down

# Rebuild all images
docker-compose build

# Start services
docker-compose up -d

# Watch logs
docker-compose logs -f
```

Or rebuild specific services:
```bash
docker-compose build feed-service
docker-compose build auth-service
docker-compose build api-gateway
docker-compose up -d
```

## Expected Behavior

1. **On Startup**:
   - All services should start successfully
   - Health endpoints should return `{"status":"UP"}`
   - No connection errors in logs

2. **During Operation**:
   - Feed Service can call User Service, Media Service, and ML Model
   - User Service can notify Feed Service
   - API Gateway routes to all services
   - All timeouts are configured (3-5 seconds)

3. **Graceful Degradation**:
   - If ML Model is down, Feed Service falls back to basic ranking
   - If Feed Service is down, User Service logs error but continues
   - All HTTP clients have timeout protection

## Troubleshooting

### Service Can't Reach Another Service
```bash
# Check if all services are running
docker-compose ps

# Check service logs
docker logs sb_feed_service
docker logs sb_user_service

# Test DNS resolution
docker exec sb_feed_service ping user-service
docker exec sb_feed_service ping media-service
docker exec sb_feed_service ping ml-model
```

### Wrong URLs Being Used
```bash
# Verify environment variables are set
docker exec sb_feed_service env | findstr FEED_

# Check if docker profile is active in API Gateway
docker exec sb_api_gateway env | findstr SPRING_PROFILES
# Should show: SPRING_PROFILES_ACTIVE=docker
```

### Port Conflicts
```bash
# Check what's using the ports
netstat -ano | findstr :8080
netstat -ano | findstr :8081
netstat -ano | findstr :8082
netstat -ano | findstr :8083
netstat -ano | findstr :8084
netstat -ano | findstr :5000
```

## Next Steps

1. **Rebuild the services** with the new configurations
2. **Start docker-compose** and wait for all services to be ready
3. **Run verification script** to confirm communication
4. **Monitor logs** for any connection issues
5. **Test end-to-end flows** through API Gateway

## Files Created/Modified Summary

### Created:
- `verify-communication.bat`
- `MICROSERVICES_COMMUNICATION.md`
- `MICROSERVICES_SETUP_SUMMARY.md` (this file)

### Modified:
- `docker-compose.yml`
- `feed-service/src/main/resources/application.properties`
- `feed-service/src/main/java/com/pm/feedservice/infrastructure/config/WebClientConfig.java`
- `feed-service/pom.xml`
- `auth-service/src/main/resources/application.properties`
- `auth-service/pom.xml`
- `api-gateway/src/main/resources/application.yml`
- `api-gateway/src/main/resources/application-docker.yml`
- `api-gateway/pom.xml`
- `user-service/src/main/resources/application.properties`

All changes are backward compatible and maintain local development support.

