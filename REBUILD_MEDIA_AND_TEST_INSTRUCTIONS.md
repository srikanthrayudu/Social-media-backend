# Media Service Rebuild and Feed Testing Instructions

## Current Status
The services appear to be in an unknown state. This guide will help you rebuild the media service and run feed testing.

## Prerequisites
Ensure you have one of the following installed:
- Docker + Docker Compose
- Podman + Podman Compose

## Step-by-Step Instructions

### Option 1: Using Docker Compose

```bash
cd /home/srikanth-r/Desktop/social-media-backend

# 1. Stop and remove the current media service container
docker-compose stop media-service
docker-compose rm -f media-service

# 2. Rebuild the media service image
docker-compose build media-service

# 3. Start the media service
docker-compose up -d media-service

# 4. Wait for service to start (30-60 seconds)
sleep 30

# 5. Check service health
docker-compose logs --tail=50 media-service
curl http://localhost:8082/actuator/health

# 6. Run feed testing
bash test-feed-flow.sh
```

### Option 2: Using Podman Compose

```bash
cd /home/srikanth-r/Desktop/social-media-backend

# 1. Stop and remove the current media service container
podman-compose -f docker-compose.yml -f compose.podman.override.yml stop media-service
podman-compose -f docker-compose.yml -f compose.podman.override.yml rm -f media-service

# 2. Rebuild the media service image
podman-compose -f docker-compose.yml -f compose.podman.override.yml build media-service

# 3. Start the media service
podman-compose -f docker-compose.yml -f compose.podman.override.yml up -d media-service

# 4. Wait for service to start (30-60 seconds)
sleep 30

# 5. Check service health
podman logs media-service --tail=50
curl http://localhost:8082/actuator/health

# 6. Run feed testing
bash test-feed-flow.sh
```

### Option 3: Using Systemd + Quadlet (if configured)

```bash
cd /home/srikanth-r/Desktop/social-media-backend

# 1. Install quadlet configuration (if not already done)
mkdir -p ~/.config/containers/systemd
cp -r quadlet/* ~/.config/containers/systemd/
systemctl --user daemon-reload

# 2. Restart media service
systemctl --user restart social-media-service.service

# 3. Wait for service to start
sleep 30

# 4. Check service status
systemctl --user status social-media-service.service
journalctl --user -u social-media-service.service -n 50

# 5. Check health endpoint
curl http://localhost:8082/actuator/health

# 6. Run feed testing
bash test-feed-flow.sh
```

### Option 4: Rebuild All Services (if multiple services need rebuilding)

```bash
cd /home/srikanth-r/Desktop/social-media-backend

# Use the comprehensive deployment script
bash deploy-all-services.sh
```

## Quick Service Status Check

Run this to check which services are currently running:

```bash
# Check running containers
docker ps  # or: podman ps

# Check port availability
nc -zv localhost 8080  # API Gateway
nc -zv localhost 8082  # Media Service
nc -zv localhost 8083  # Feed Service

# Check health endpoints
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8082/actuator/health  # Media Service
curl http://localhost:8083/actuator/health  # Feed Service
```

## Feed Testing Details

The `test-feed-flow.sh` script tests the complete flow:

1. **Service Health Checks**
   - Verifies API Gateway, Media Service, and Feed Service are running

2. **Internal Endpoint Test**
   - Tests Media Service internal endpoint: `/internal/reels/category/Music`
   - Verifies 403 fix is applied

3. **Authentication**
   - Logs in with test user: `demotest` / `Demo@test1`
   - Obtains JWT token

4. **Feed Generation**
   - Fetches feed through API Gateway
   - Tests complete flow: API Gateway → Feed Service → Media Service → ML Model

5. **Log Verification**
   - Checks Feed Service logs for successful feed generation

## Expected Test Output

```
==========================================
Feed Service Complete Flow - Quick Test
==========================================

Step 1: Checking Services...
✓ API Gateway is UP
✓ Media Service is UP
✓ Feed Service is UP

Step 2: Testing Media Service Internal Endpoint...
✓ Internal endpoint accessible (HTTP 200)
  Fetched 5 reels from Music category

Step 3: Logging In...
✓ Login successful
  User ID: 1
  Token: eyJhbGciOiJIUzI1NiIsInR5cCI6...

Step 4: Fetching Feed Through Complete Flow...
✓ Feed fetched successfully (HTTP 200)
  Retrieved: 10 reels
  Duration: 1234ms

Sample Reel:
  ID: 123
  Title: Amazing Video
  Category: Music
  Views: 10,234
  Score: 0.85

Step 5: Checking Feed Service Logs...
✓ Feed generation logged successfully

==========================================
✓ All Tests Passed!
==========================================
```

## Troubleshooting

### If services don't start:

```bash
# Check logs
docker-compose logs media-service  # or: podman logs media-service

# Check if dependent services are running
docker-compose ps

# Restart all infrastructure services
docker-compose up -d postgres-media minio redis rabbitmq
```

### If build fails:

```bash
# Build with verbose output
docker-compose build --no-cache --progress=plain media-service

# Or build using Maven directly
cd media-service
mvn clean package -DskipTests
```

### If tests fail:

1. Ensure all required services are running (check `docker-compose ps`)
2. Verify database connections are working
3. Check that test user exists in the database
4. Review service logs for errors

## Service Dependencies

For Media Service to work properly, these services must be running:
- postgres-media (port 5432 internally, 5433 externally)
- minio (ports 9000, 9001)
- redis (port 6379)
- rabbitmq (port 5672)
- eureka-server (port 8761)
- user-service (port 8081)

For Feed Testing to work, additionally need:
- api-gateway (port 8080)
- feed-service (port 8083)
- auth-service (port 8084)
- ml-model (port 5000)

## Quick Actions

I've created a script that automates the rebuild and testing:

```bash
bash /home/srikanth-r/Desktop/social-media-backend/rebuild-media-and-test-feed.sh
```

Or use the existing script:

```bash
bash /home/srikanth-r/Desktop/social-media-backend/rebuild-and-restart-media.sh
```

Then run tests:

```bash
bash /home/srikanth-r/Desktop/social-media-backend/test-feed-flow.sh
```

