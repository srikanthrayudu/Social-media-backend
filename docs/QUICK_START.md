# Quick Start Guide - Microservices Communication

## ✅ All microservices are now properly configured to communicate with each other!

## What Was Fixed

1. **Feed Service** - Fixed environment variable mapping for service URLs
2. **User Service** - Added configuration to notify Feed Service
3. **Docker Compose** - Added all necessary environment variables
4. **Health Monitoring** - Added actuator endpoints to all services
5. **Documentation** - Created comprehensive guides and verification scripts

## Quick Start (3 Steps)

### Step 1: Rebuild Everything
```bash
rebuild-and-start.bat
```
This will:
- Stop all containers
- Rebuild images with new dependencies
- Start all services
- Run initial health checks

### Step 2: Verify Communication
```bash
verify-communication.bat
```
This will test:
- All service health endpoints
- API Gateway routing
- Inter-service connectivity

### Step 3: Monitor Services
```bash
# Watch all logs
docker-compose logs -f

# Watch specific service
docker logs -f sb_feed_service
docker logs -f sb_user_service
docker logs -f sb_api_gateway
```

## Service URLs

| Service | Health Endpoint | Main Endpoint |
|---------|----------------|---------------|
| API Gateway | http://localhost:8080/actuator/health | http://localhost:8080 |
| User Service | http://localhost:8081/actuator/health | http://localhost:8081/users |
| Media Service | http://localhost:8082/actuator/health | http://localhost:8082/media |
| Feed Service | http://localhost:8083/actuator/health | http://localhost:8083/feed |
| Auth Service | http://localhost:8084/actuator/health | http://localhost:8084/api/auth |
| ML Model | http://localhost:5000/health | http://localhost:5000/rank |

## Communication Flows

### 1. Feed Request Flow
```
Client → API Gateway (8080)
       → Feed Service (8083)
         → User Service (8081) [get preferences]
         → Media Service (8082) [get content]
         → ML Model (5000) [rank items]
       ← Feed Response
```

### 2. User Preference Update Flow
```
Client → API Gateway (8080)
       → User Service (8081)
         → Feed Service (8083) [notify changes]
       ← Success Response
```

### 3. Media Upload Flow
```
Client → API Gateway (8080)
       → Media Service (8082)
         → MinIO (9000) [store file]
         → PostgreSQL [store metadata]
       ← Media URL
```

## Environment Variables (Docker)

All services automatically use these when running in Docker:

### Feed Service
- `FEED_USER_BASE_URL=http://user-service:8081`
- `FEED_MEDIA_BASE_URL=http://media-service:8082`
- `FEED_ML_BASE_URL=http://ml-model:5000`

### User Service
- `FEED_BASE_URL=http://feed-service:8083`

### API Gateway
- `SPRING_PROFILES_ACTIVE=docker` (uses service names instead of localhost)

## Troubleshooting Quick Fixes

### Services not starting?
```bash
docker-compose down
docker-compose up -d
docker-compose ps
```

### Can't reach a service?
```bash
# Test from inside container
docker exec sb_feed_service curl http://user-service:8081/actuator/health
docker exec sb_user_service curl http://feed-service:8083/actuator/health
```

### Need to rebuild?
```bash
docker-compose build <service-name>
docker-compose up -d <service-name>
```

### Check environment variables?
```bash
docker exec sb_feed_service env | findstr FEED_
docker exec sb_user_service env | findstr FEED_
```

## Files Reference

- `README.md` - General project overview
- `MICROSERVICES_COMMUNICATION.md` - Detailed communication architecture
- `MICROSERVICES_SETUP_SUMMARY.md` - Complete changelog and instructions
- `verify-communication.bat` - Automated testing script
- `rebuild-and-start.bat` - Quick rebuild and restart
- `docker-compose.yml` - Service orchestration

## Need Help?

1. Check `MICROSERVICES_COMMUNICATION.md` for detailed architecture
2. Check `MICROSERVICES_SETUP_SUMMARY.md` for what changed
3. Run `verify-communication.bat` to test everything
4. Check logs: `docker-compose logs -f`

## Success Indicators

✅ All health endpoints return `{"status":"UP"}`
✅ No connection timeouts in logs
✅ API Gateway routes work through http://localhost:8080
✅ Services can call each other using Docker DNS names

---

**Everything is configured and ready to go!** Just run `rebuild-and-start.bat` to begin.

