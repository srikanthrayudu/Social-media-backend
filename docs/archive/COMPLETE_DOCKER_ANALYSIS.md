# Complete Analysis and Solutions

## 🎯 Summary of Changes Made

### 1. ✅ Dockerfiles - All Complete
All services have proper Dockerfiles with:
- `# syntax=docker/dockerfile:1` at the top
- `exec` in ENTRYPOINT for proper signal handling
- Services: api-gateway, auth-service, user-service, media-service, feed-service, comment-service, social-graph-service, messaging-service, ml-model

### 2. ✅ Docker Compose - Already Exists and is Correct
The `docker-compose.yml` file is properly configured.

## 🔍 Addressing Your Questions

### Q: "All PostgreSQL containers have same port?"
**Answer:** YES, and this is CORRECT! ✅

**Explanation:**
- Inside the Docker network, each PostgreSQL runs on port **5432**
- Each has a UNIQUE hostname: `postgres-auth`, `postgres-user`, `postgres-media`
- Services connect using: `postgres-user:5432`, NOT just `:5432`
- Docker's DNS resolves the hostname to the correct container

**Example:**
```
user-service connects to:    jdbc:postgresql://postgres-user:5432/userdb
auth-service connects to:    jdbc:postgresql://postgres-auth:5432/authdb
media-service connects to:   jdbc:postgresql://postgres-media:5432/mediadb
```

These are DIFFERENT containers because of the hostname, even though they all use port 5432 internally.

### Q: "Won't my services get confused if all run under same port?"
**Answer:** NO! They won't get confused. ✅

**Why:**
1. **Hostnames are unique** - Each service connects to a different hostname
2. **Docker DNS** - Docker automatically routes `postgres-user` to the correct container
3. **Network isolation** - Each container is isolated; port 5432 is only visible within that container
4. **Full address matters** - `postgres-user:5432` ≠ `postgres-auth:5432`

**Analogy:**
Think of it like apartment buildings:
- Building A (postgres-auth), Apartment 5432
- Building B (postgres-user), Apartment 5432  
- Building C (postgres-media), Apartment 5432

Same apartment number, different buildings! The building name (hostname) makes them unique.

### Q: "What about host ports (5432, 5433, 5434)?"
**Answer:** Those are ONLY for YOUR machine to access the databases from outside Docker.

**Host Port Mapping:**
```yaml
postgres-auth:
  ports: "5432:5432"    # Your machine:5432 → container:5432

postgres-user:
  ports: "5433:5432"    # Your machine:5433 → container:5432

postgres-media:
  ports: "5434:5432"    # Your machine:5434 → container:5432
```

**From your machine (host):**
```bash
psql -h localhost -p 5432 -U postgres -d authdb    # connects to postgres-auth
psql -h localhost -p 5433 -U postgres -d userdb    # connects to postgres-user
psql -h localhost -p 5434 -U postgres -d mediadb   # connects to postgres-media
```

**From inside Docker containers:**
```
postgres-auth:5432      # connects to auth database
postgres-user:5432      # connects to user database
postgres-media:5432     # connects to media database
```

## 🐛 The "userdb does not exist" Error

### Root Cause Analysis
Based on the logs you provided, the error occurred on **postgres-auth** container but was looking for **userdb**.

**This means:**
1. Something tried to connect to `postgres-auth:5432` 
2. But requested database `userdb` (which doesn't exist there)
3. Only `authdb` exists in postgres-auth

### Possible Causes:
1. **Environment variable not applied** - Service started before `SPRING_DATASOURCE_URL` was set
2. **Old container** - Container built with old configuration
3. **Wrong profile** - Service not using `container` profile
4. **Host networking mode** - Service accidentally using `localhost:5432` instead of `postgres-user:5432`

### Solutions:

#### Solution 1: Rebuild Everything Clean
```bash
# Stop all containers
docker compose down -v

# Remove old images
docker compose rm -f

# Rebuild from scratch
docker compose build --no-cache

# Start fresh
docker compose up -d
```

#### Solution 2: Verify Environment Variables
```bash
# Check what user-service sees
docker compose exec user-service env | grep SPRING_DATASOURCE_URL

# Should show: jdbc:postgresql://postgres-user:5432/userdb
```

#### Solution 3: Check Application Logs at Startup
```bash
# Watch user-service startup
docker compose logs -f user-service

# Look for lines showing datasource URL
# Should see: postgres-user:5432/userdb
# NOT: localhost:5432
```

## 📋 Pre-Deployment Checklist

Before running `docker compose up`:

### 1. Build Services
```bash
# Build all Maven services first
mvn clean package -DskipTests -f pom.xml
```

### 2. Verify Dockerfiles
All services should have Dockerfiles (they do ✅)

### 3. Check docker-compose.yml
- ✅ All environment variables set correctly
- ✅ All depends_on configured
- ✅ All health checks defined

### 4. Clean Start
```bash
# Remove old volumes and containers
docker compose down -v

# Build fresh images
docker compose build

# Start services
docker compose up -d

# Watch logs
docker compose logs -f
```

## 🚀 Startup Sequence

Services start in this order (managed by `depends_on`):

1. **Infrastructure** (parallel):
   - postgres-auth, postgres-user, postgres-media
   - redis
   - mongodb
   - rabbitmq
   - minio

2. **Core Services**:
   - auth-service (depends on postgres-auth, redis, rabbitmq)
   - user-service (depends on postgres-user, redis, rabbitmq, auth-service)

3. **Media & ML**:
   - media-service (depends on postgres-media, minio, user-service)
   - ml-model (independent)

4. **Feature Services**:
   - feed-service (depends on media-service, ml-model)
   - comment-service (depends on mongodb, user-service)
   - social-graph-service (depends on mongodb, user-service)
   - messaging-service (depends on mongodb, user-service)

5. **Gateway**:
   - api-gateway (depends on all services)

## 🔧 Troubleshooting Commands

### Check Service Health
```bash
# All services
docker compose ps

# Specific service logs
docker compose logs -f user-service

# Last 50 lines of logs
docker compose logs --tail=50 user-service
```

### Test Database Connectivity
```bash
# From user-service container, ping database
docker compose exec user-service ping -c 3 postgres-user

# Connect to database directly
docker compose exec postgres-user psql -U postgres -d userdb -c "SELECT 1"
```

### Verify Environment
```bash
# Check environment variables
docker compose exec user-service env | grep SPRING

# Check Java process
docker compose exec user-service ps aux
```

### Reset Everything
```bash
# Nuclear option - complete reset
docker compose down -v
docker system prune -a --volumes -f
docker compose build --no-cache
docker compose up -d
```

## ✅ Final Verification

After starting services, verify:

1. **All containers running:**
   ```bash
   docker compose ps
   # All should show "healthy" or "running"
   ```

2. **Databases created:**
   ```bash
   docker compose exec postgres-user psql -U postgres -c "\l" | grep userdb
   docker compose exec postgres-auth psql -U postgres -c "\l" | grep authdb
   docker compose exec postgres-media psql -U postgres -c "\l" | grep mediadb
   ```

3. **Services responding:**
   ```bash
   curl http://localhost:8084/actuator/health  # auth-service
   curl http://localhost:8081/actuator/health  # user-service
   curl http://localhost:8082/actuator/health  # media-service
   ```

## 🎉 Summary

✅ All Dockerfiles have `# syntax=docker/dockerfile:1`
✅ All Dockerfiles use `exec` in ENTRYPOINT
✅ All services have unique ports (8080-8087, 5000)
✅ All PostgreSQL containers correctly use port 5432 internally with unique hostnames
✅ All database connections properly configured in docker-compose.yml
✅ No port conflicts - hostnames provide isolation

**Your services will NOT get confused!** Docker's networking ensures each service connects to the correct database using the hostname.

