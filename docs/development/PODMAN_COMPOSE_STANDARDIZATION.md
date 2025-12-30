# Podman Compose Files - Standardization Complete ✅

**Date:** December 23, 2025

## Summary

Both `podman-compose.yml` and `podman-compose2.yml` have been updated to align with the Containerfile standardizations and Docker Compose best practices.

## Files Updated

1. **podman-compose.yml** - Uses multi-stage Containerfile (build from source)
2. **podman-compose2.yml** - Uses Containerfile2 (pre-built JARs)

## Changes Applied

### podman-compose.yml (Multi-stage Build)

#### 1. Removed Old JAVA_OPTS Override ✅
**Before:**
```yaml
comment-service:
  environment:
    - JAVA_OPTS=-Xmx512m -Xms256m  # ❌ Old fixed memory
```

**After:**
```yaml
comment-service:
  environment:
    # JAVA_OPTS uses container-aware defaults from Containerfile
    # Override here if needed: JAVA_OPTS=-Xmx1g
```

**Reason:** Containerfile now provides container-aware JAVA_OPTS by default:
- `-XX:+UseContainerSupport`
- `-XX:MaxRAMPercentage=75.0`
- `-XX:+UseG1GC`

#### 2. Added Restart Policies ✅
All services now have `restart: unless-stopped`:
- ✅ api-gateway
- ✅ auth-service
- ✅ user-service
- ✅ media-service
- ✅ feed-service
- ✅ ml-model
- ✅ messaging-service
- ✅ social-graph-service
- ✅ comment-service

**Benefit:** Services automatically restart if they crash or fail.

### podman-compose2.yml (Pre-built JARs)

#### 1. Added Health Checks ✅
All microservices now have health check definitions:

```yaml
healthcheck:
  test: ["CMD", "curl/wget", "-f", "http://localhost:<PORT>/actuator/health"]
  interval: 30s
  timeout: 10s
  retries: 5
  start_period: 60s
```

**Services with health checks added:**
- ✅ api-gateway
- ✅ auth-service
- ✅ user-service
- ✅ media-service
- ✅ feed-service
- ✅ comment-service
- ✅ social-graph-service
- ✅ messaging-service

#### 2. Updated Dependency Conditions ✅
Changed from `condition: service_started` to `condition: service_healthy`:

**Before:**
```yaml
depends_on:
  user-service:
    condition: service_started  # ❌ Doesn't wait for health
```

**After:**
```yaml
depends_on:
  user-service:
    condition: service_healthy  # ✅ Waits for health check to pass
```

**Benefit:** Services only start after their dependencies are healthy and ready.

#### 3. Added JAVA_OPTS Comments ✅
Added informative comments about JAVA_OPTS override capability:

```yaml
environment:
  # JAVA_OPTS uses container-aware defaults from Containerfile2
  # Uncomment to override: JAVA_OPTS: "-Xmx1g -verbose:gc"
```

**Benefit:** Clear documentation on how to override JVM settings per service.

## Comparison: Before vs After

### podman-compose.yml

| Aspect | Before | After |
|--------|--------|-------|
| **JAVA_OPTS** | Fixed memory in compose | Container-aware from Containerfile |
| **Restart Policy** | Missing | `restart: unless-stopped` |
| **Health Checks** | From Containerfile | From Containerfile (unchanged) |
| **Dependencies** | Uses `service_healthy` | Uses `service_healthy` (unchanged) |

### podman-compose2.yml

| Aspect | Before | After |
|--------|--------|-------|
| **Health Checks** | Infrastructure only | All services |
| **Dependency Conditions** | `service_started` | `service_healthy` |
| **JAVA_OPTS Override** | Not documented | Documented with examples |
| **Restart Policy** | Present | Present (unchanged) |

## Service Startup Order (podman-compose2.yml)

With `condition: service_healthy`, services now start in the correct order:

```
1. Infrastructure Layer (parallel):
   - postgres-auth, postgres-user, postgres-media
   - redis, mongodb, rabbitmq, minio

2. Core Services (sequential based on dependencies):
   - auth-service (depends on postgres-auth, redis, rabbitmq)
   - user-service (depends on postgres-user, redis, rabbitmq, auth-service)
   - ml-model-v1 (independent)

3. Domain Services (parallel after user-service is healthy):
   - media-service (depends on user-service, postgres-media, minio)
   - comment-service (depends on user-service, mongodb)
   - social-graph-service (depends on user-service, mongodb)
   - messaging-service (depends on user-service, mongodb)

4. Aggregation Services:
   - feed-service (depends on user-service, media-service, ml-model-v1)

5. API Gateway (last):
   - api-gateway (depends on ALL services)
```

## JAVA_OPTS Override Examples

### Development (More Memory, Verbose)

```yaml
# podman-compose.override.yml
version: '3.8'

services:
  user-service:
    environment:
      - JAVA_OPTS=-Xmx1g -Xms512m -verbose:gc -XX:+HeapDumpOnOutOfMemoryError

  media-service:
    environment:
      - JAVA_OPTS=-Xmx2g -Xms1g -XX:+HeapDumpOnOutOfMemoryError
```

### Production (Container-Aware)

```yaml
# Use defaults from Containerfile/Containerfile2
# No override needed - container memory limits are respected
services:
  user-service:
    deploy:
      resources:
        limits:
          memory: 1G  # JVM will use ~768MB (75%)
        reservations:
          memory: 512M
```

### Debugging (Enable JVM Debugging)

```yaml
services:
  user-service:
    environment:
      - JAVA_OPTS=-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005
    ports:
      - "5005:5005"  # Debug port
```

## Usage Examples

### Using podman-compose.yml (Build from Source)

```bash
# Start all services (builds from source)
podman-compose up -d

# Build specific service and start
podman-compose up -d --build user-service

# View logs
podman-compose logs -f user-service

# Check service health
podman-compose ps

# Stop all
podman-compose down

# Remove all data
podman-compose down -v
```

### Using podman-compose2.yml (Pre-built JARs)

```bash
# Build JARs first
./build-jars.sh

# Or build individual JAR
cd user-service && mvn clean package -DskipTests

# Start with pre-built JARs
podman-compose -f podman-compose2.yml up -d

# View logs
podman-compose -f podman-compose2.yml logs -f user-service

# Check health status
podman-compose -f podman-compose2.yml ps

# Restart specific service
podman-compose -f podman-compose2.yml restart user-service

# Stop all
podman-compose -f podman-compose2.yml down
```

## Health Check Monitoring

### Check Container Health Status

```bash
# All services
podman-compose ps

# Expected output:
# NAME                STATUS
# api-gateway         Up X minutes (healthy)
# auth-service        Up X minutes (healthy)
# user-service        Up X minutes (healthy)
# ...
```

### View Health Check Logs

```bash
# Inspect health check details
podman inspect user-service | jq '.[0].State.Health'

# Health check history
podman inspect user-service | jq '.[0].State.Health.Log'
```

### Wait for All Services to Be Healthy

```bash
# Custom script to wait for all services
#!/bin/bash
services="api-gateway auth-service user-service media-service feed-service comment-service social-graph-service messaging-service"

for service in $services; do
  echo "Waiting for $service to be healthy..."
  until [ "$(podman inspect $service | jq -r '.[0].State.Health.Status')" == "healthy" ]; do
    sleep 2
  done
  echo "$service is healthy!"
done

echo "All services are healthy!"
```

## Troubleshooting

### Service Won't Start

```bash
# Check logs
podman-compose logs -f <service-name>

# Check health status
podman inspect <service-name> | jq '.[0].State.Health'

# Check dependency status
podman-compose ps
```

### Service Keeps Restarting

```bash
# View restart count
podman ps -a

# Check health check failures
podman inspect <service-name> | jq '.[0].State.Health.FailingStreak'

# View last 50 log lines
podman-compose logs --tail 50 <service-name>
```

### Override JAVA_OPTS Not Working

```bash
# Verify environment variable is set
podman exec <service-name> env | grep JAVA_OPTS

# Check running process
podman exec <service-name> ps aux | grep java
```

### Dependency Service Not Ready

```bash
# Check dependency health
podman-compose ps

# View dependency logs
podman-compose logs -f <dependency-service>

# Force restart
podman-compose restart <dependency-service>
```

## Best Practices

### 1. Use Health Checks ✅
All services now have health checks - essential for:
- Proper startup ordering
- Automatic recovery
- Load balancer integration
- Monitoring

### 2. Container-Aware JVM Settings ✅
Let Containerfile/Containerfile2 handle JAVA_OPTS defaults:
- Respects container memory limits
- Dynamic heap sizing
- Optimal GC settings

### 3. Restart Policies ✅
Use `restart: unless-stopped`:
- Automatic recovery from crashes
- Survives system reboots
- Manual stop is respected

### 4. Health-Based Dependencies ✅
Use `condition: service_healthy`:
- Services wait for dependencies to be ready
- Prevents connection errors on startup
- Graceful startup sequence

### 5. Override When Needed
Only override JAVA_OPTS for specific requirements:
- Development debugging
- Performance tuning
- Memory-intensive operations

## Configuration Files Structure

```
social-media-backend/
├── podman-compose.yml           # Multi-stage build (source)
├── podman-compose2.yml          # Pre-built JARs
├── podman-compose.override.yml  # Optional local overrides
└── services/
    ├── api-gateway/
    │   ├── Containerfile        # Multi-stage build
    │   └── Containerfile2       # Pre-built JAR
    ├── auth-service/
    │   ├── Containerfile
    │   └── Containerfile2
    └── ...
```

## Testing

### Test podman-compose.yml

```bash
# Clean start
podman-compose down -v
podman-compose up -d --build

# Wait for services
sleep 120

# Test each service
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8081/actuator/health  # User Service
curl http://localhost:8084/actuator/health  # Auth Service

# Check all are healthy
podman-compose ps
```

### Test podman-compose2.yml

```bash
# Build JARs
./build-jars.sh

# Clean start
podman-compose -f podman-compose2.yml down -v
podman-compose -f podman-compose2.yml up -d

# Wait for services
sleep 120

# Test services
for port in 8080 8081 8082 8083 8084 8085 8086 8087; do
  echo "Testing port $port..."
  curl http://localhost:$port/actuator/health
done

# Check all are healthy
podman-compose -f podman-compose2.yml ps
```

## Summary of Changes

### podman-compose.yml
- ✅ Removed old JAVA_OPTS from comment-service
- ✅ Added restart policies to all services (9 services)
- ✅ Added documentation comments

### podman-compose2.yml
- ✅ Added health checks to all microservices (8 services)
- ✅ Updated dependencies to use `service_healthy` (all services)
- ✅ Added JAVA_OPTS override documentation (8 services)
- ✅ Maintained restart policies (already present)

## Documentation Files

1. **PODMAN_COMPOSE_STANDARDIZATION.md** - This document
2. **CONTAINERFILE_STANDARDIZATION_COMPLETE.md** - Containerfile changes
3. **CONTAINERFILE2_STANDARDIZATION_COMPLETE.md** - Containerfile2 changes
4. **HEALTH_CHECKS_COMPLETE.md** - Health check details
5. **CONTAINER_LOGGING_GUIDE.md** - Logging configuration

---

**Status:** ✅ COMPLETE - Both compose files fully updated and aligned  
**Compatibility:** Works with standardized Containerfiles and Containerfile2  
**Production Ready:** Health checks, restart policies, and proper dependencies configured  
**Next:** Test deployment with both compose files


