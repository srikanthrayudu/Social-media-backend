# Docker Setup Summary

## ✅ All Dockerfiles Created and Updated

All services now have proper Dockerfiles with:
- ✅ `# syntax=docker/dockerfile:1` directive at the top
- ✅ `exec` command in ENTRYPOINT for proper signal handling
- ✅ `STOPSIGNAL SIGTERM` for graceful shutdown

### Services with Dockerfiles:
1. ✅ **api-gateway** - Port 8080
2. ✅ **auth-service** - Port 8084
3. ✅ **user-service** - Port 8081
4. ✅ **media-service** - Port 8082
5. ✅ **feed-service** - Port 8083
6. ✅ **comment-service** - Port 8085
7. ✅ **social-graph-service** - Port 8086
8. ✅ **messaging-service** - Port 8087
9. ✅ **ml-model** - Port 5000 (Python service)

## 🔧 Port Configuration

### Container Ports (Internal Network)
All services communicate using these ports **inside** the Docker network:

**PostgreSQL Databases:**
- postgres-auth: `postgres-auth:5432` → authdb
- postgres-user: `postgres-user:5432` → userdb
- postgres-media: `postgres-media:5432` → mediadb

**Host Port Mappings:**
- postgres-auth: `5432:5432` (host:container)
- postgres-user: `5433:5432` (host:container)
- postgres-media: `5434:5432` (host:container)

**Key Point:** Services use hostnames like `postgres-user:5432`, NOT port 5433. Port 5433 is only for accessing from your host machine.

## 🚫 Common Issues Explained

### Issue: "database userdb does not exist" on postgres-auth

**Root Cause:** Service is connecting to wrong PostgreSQL instance.

**How it happens:**
- If `SPRING_DATASOURCE_URL` environment variable is not set correctly
- If the service uses hardcoded `localhost:5432` instead of `postgres-user:5432`
- If environment variables are overridden by application.properties

**Solution:**
1. Ensure `SPRING_PROFILES_ACTIVE=container` is set
2. Verify `application-container.properties` has correct datasource URL
3. Check that docker-compose environment variables are applied

### Network Isolation

Each PostgreSQL container runs on port 5432 **internally**, but this is fine because:
1. Each container has a unique hostname (postgres-auth, postgres-user, postgres-media)
2. Docker's DNS resolves these hostnames correctly
3. Services connect to `postgres-user:5432`, not just `:5432`
4. The containers are isolated in the same network but use different hostnames

## 📋 Environment Variables

Each service must set `SPRING_PROFILES_ACTIVE=container` to use container-specific configuration.

### Auth Service
```yaml
SPRING_DATASOURCE_URL: jdbc:postgresql://postgres-auth:5432/authdb
```

### User Service
```yaml
SPRING_DATASOURCE_URL: jdbc:postgresql://postgres-user:5432/userdb
```

### Media Service
```yaml
SPRING_DATASOURCE_URL: jdbc:postgresql://postgres-media:5432/mediadb
```

## 🏗️ Docker Compose Structure

The docker-compose.yml is properly configured with:
- ✅ Single network: `social-backend-network`
- ✅ Health checks for all infrastructure services
- ✅ Proper depends_on with condition: service_healthy
- ✅ Named volumes for data persistence
- ✅ Unique hostnames for each service
- ✅ Correct port mappings

## 🚀 How to Use

### Build and Run
```bash
# Build all services
docker compose build

# Start all services
docker compose up -d

# View logs
docker compose logs -f [service-name]

# Check status
docker compose ps
```

### Troubleshooting

1. **Check which database a service is connecting to:**
   ```bash
   docker compose logs user-service | grep -i "datasource\|database\|postgres"
   ```

2. **Verify environment variables:**
   ```bash
   docker compose exec user-service env | grep SPRING
   ```

3. **Check PostgreSQL databases:**
   ```bash
   # Connect to postgres-user
   docker compose exec postgres-user psql -U postgres -d userdb -c "\l"
   
   # Connect to postgres-auth
   docker compose exec postgres-auth psql -U postgres -d authdb -c "\l"
   ```

4. **Verify network connectivity:**
   ```bash
   docker compose exec user-service ping -c 3 postgres-user
   ```

## ✨ All Fixed Issues

1. ✅ All Dockerfiles have `# syntax=docker/dockerfile:1`
2. ✅ All ENTRYPOINT commands use `exec` for proper signal handling
3. ✅ All services have correct port configurations
4. ✅ Database connections use proper hostnames
5. ✅ Environment variables properly configured in docker-compose.yml

## 📝 Notes

- Container ports (5432) are used for inter-container communication
- Host ports (5432, 5433, 5434) are for accessing from your local machine
- Services should NEVER use host ports; they use container hostnames
- The same port (5432) can be used by multiple containers because they have unique hostnames

