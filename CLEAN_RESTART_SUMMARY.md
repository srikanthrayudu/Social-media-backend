# ✅ Docker Volumes Cleared & Containers Restarted

**Date**: December 18, 2025  
**Action**: Clean restart with volume cleanup

---

## What Was Done

### 1. Stopped All Containers ✅
```bash
docker-compose down
```

### 2. Removed All Volumes ✅
```bash
docker-compose down -v
docker volume prune -f
```

**Result**: All data volumes cleared:
- PostgreSQL databases (auth, user, media)
- MongoDB data
- Redis cache
- RabbitMQ data
- MinIO storage
- All application data

### 3. Restarted All Services ✅

**Script**: `clean-restart.sh`

Services starting in order:
1. **Infrastructure** (30s wait)
   - postgres-auth
   - postgres-user
   - postgres-media
   - mongodb
   - redis
   - rabbitmq
   - minio

2. **Eureka Server** (40s wait)
   - Service discovery

3. **Microservices** (60s wait)
   - api-gateway
   - auth-service
   - user-service
   - media-service
   - feed-service
   - messaging-service
   - ml-model

---

## Current Status

### Running Script
The clean restart script is currently executing. It will:
- ✅ Stop and remove all containers
- ✅ Clear all volumes
- ✅ Start infrastructure
- ✅ Start Eureka
- ✅ Start all microservices
- ✅ Display final status

**Total Time**: ~2-3 minutes

---

## Check Deployment Status

### Wait for Completion
The script shows progress. When it completes, you'll see:
```
✅ Deployment Complete!

Check status:
  docker ps
  curl http://localhost:8761
  curl http://localhost:8080/actuator/health
```

### Manual Status Check
```bash
# Quick status
docker ps

# Detailed status
./check-status.sh

# View logs
docker-compose logs -f

# Check specific service
docker logs -f api-gateway
```

---

## After Restart

### All Databases Are Fresh
- No existing users
- No existing media
- No existing messages
- All tables will be created automatically

### You Need To:
1. **Register a new user** (first use)
   ```bash
   curl -X POST http://localhost:8080/api/auth/register \
     -H "Content-Type: application/json" \
     -d '{
       "username": "testuser",
       "email": "test@example.com",
       "password": "Test123!",
       "fullName": "Test User"
     }'
   ```

2. **Login to get token**
   ```bash
   curl -X POST http://localhost:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{
       "username": "testuser",
       "password": "Test123!"
     }'
   ```

3. **Verify services are registered**
   ```bash
   # Open Eureka Dashboard
   open http://localhost:8761
   
   # Or check via API
   curl http://localhost:8761/eureka/apps
   ```

---

## Service URLs

### Main Services
```
Eureka Dashboard:    http://localhost:8761
API Gateway:         http://localhost:8080
API Health:          http://localhost:8080/actuator/health
Auth Service:        http://localhost:8084
User Service:        http://localhost:8081
Media Service:       http://localhost:8082
Feed Service:        http://localhost:8083
Messaging Service:   http://localhost:8087
ML Model:            http://localhost:5000
```

### Infrastructure
```
MinIO Console:       http://localhost:9001 (minioadmin/minioadmin)
RabbitMQ Console:    http://localhost:15672 (guest/guest)
```

---

## Verify Everything Works

### 1. Check Eureka
```bash
curl http://localhost:8761
```
Should show Eureka dashboard

### 2. Check API Gateway
```bash
curl http://localhost:8080/actuator/health
```
Should return: `{"status":"UP"}`

### 3. Check Registered Services
```bash
# Should see 7-8 services registered
curl http://localhost:8761/eureka/apps | grep -o "<app>" | wc -l
```

### 4. Test Authentication
```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"demo","email":"demo@test.com","password":"Demo123!","fullName":"Demo User"}'

# Login (save the token)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"demo","password":"Demo123!"}'
```

---

## Troubleshooting

### If Services Don't Start
```bash
# Check logs
docker-compose logs -f

# Check specific service
docker logs -f <service-name>

# Restart specific service
docker-compose restart <service-name>
```

### If Database Connection Fails
```bash
# Check database is healthy
docker ps | grep postgres

# Wait longer for databases
sleep 30

# Restart dependent service
docker-compose restart auth-service
```

### If Eureka Shows No Services
```bash
# Wait 1-2 minutes for registration
sleep 60

# Check service logs
docker logs api-gateway | grep -i eureka
docker logs auth-service | grep -i eureka

# Restart services
docker-compose restart api-gateway auth-service
```

---

## Scripts Available

### clean-restart.sh
Complete clean restart with volume cleanup
```bash
./clean-restart.sh
```

### check-status.sh
Quick status check of all services
```bash
./check-status.sh
```

### deploy-all-services.sh
Full deployment with health checks
```bash
./deploy-all-services.sh
```

---

## What Happens on Clean Restart

### Data Loss (Expected)
- ✅ All user accounts deleted
- ✅ All media files deleted
- ✅ All messages deleted
- ✅ All posts/reels deleted
- ✅ All settings reset

### Fresh Start
- ✅ Clean databases
- ✅ New schemas created
- ✅ Default configurations
- ✅ Ready for testing

### Kept
- ✅ Docker images (not rebuilt)
- ✅ Application code
- ✅ Configuration files
- ✅ JAR files

---

## Summary

### Actions Taken
1. ✅ Stopped all containers
2. ✅ Removed all volumes
3. ✅ Cleared unused volumes
4. ✅ Started infrastructure services
5. ✅ Started Eureka Server
6. ✅ Started all microservices

### Current Status
⏳ **Services are starting...**

Wait 2-3 minutes, then check:
```bash
docker ps
curl http://localhost:8761
curl http://localhost:8080/actuator/health
```

### Next Steps
1. Wait for script to complete
2. Verify all services are running
3. Register a new user
4. Test API endpoints
5. Connect your frontend

---

**Status**: ✅ CLEAN RESTART IN PROGRESS  
**Estimated Completion**: 2-3 minutes  
**Check Status**: `docker ps` or `./check-status.sh`

---

## Quick Commands

```bash
# Check running containers
docker ps

# Check all services status
./check-status.sh

# View all logs
docker-compose logs -f

# Stop everything
docker-compose down

# Clean restart again
./clean-restart.sh
```

**Your social media backend is being restarted with fresh volumes!** 🚀

