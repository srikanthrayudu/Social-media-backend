# 🚀 Running in Docker - Complete Guide

## Prerequisites Check

Before running the services in Docker, ensure you have:

### 1. Docker Desktop Installed and Running ✅

**Windows:**
- Download from: https://www.docker.com/products/docker-desktop
- Install Docker Desktop for Windows
- **IMPORTANT:** Make sure Docker Desktop is running (check system tray for Docker icon)

**Linux/macOS:**
- Install Docker Engine and Docker Compose plugin
- On Ubuntu, a common setup is: docker.io + docker-compose-plugin
- Ensure your user is in the `docker` group, or use `sudo`

**To verify Docker is running:**
```cmd
docker --version
docker ps
```

Expected output:
```
Docker version 24.x.x or higher
CONTAINER ID   IMAGE   ...   (empty list is OK)
```

### 2. System Requirements
- **RAM:** At least 8GB (16GB recommended)
- **Disk Space:** At least 20GB free
- **CPU:** 4 cores recommended

---

## Step-by-Step Docker Startup

### Step 1: Start Docker

**Windows:**
1. Search for "Docker Desktop" in Start Menu
2. Click to launch
3. Wait for Docker icon in system tray to stop animating
4. Icon should show "Docker Desktop is running"

**Linux/macOS:**
- Ensure Docker Engine is installed and the daemon is running
- On Ubuntu, check: `systemctl status docker`

**Verify Docker is ready:**
```cmd
docker info
```

### Step 2: Navigate to Project Directory

**Windows:**
```cmd
cd C:\Users\srika\Desktop\sp\social-full\social-backend
```

**Linux/macOS:**
```bash
cd ~/startup/social-backend
```

### Step 3: Check Current Status
```cmd
docker compose ps
```

This shows any currently running containers.

### Step 4: Build and Start All Services

**Windows - Option A: Use the automated script (RECOMMENDED)**
```cmd
rebuild-and-start.bat
```

This will:
- ✅ Stop any running containers
- ✅ Build all service images (takes 5-10 minutes first time)
- ✅ Start all services
- ✅ Run health checks

**Linux/macOS - Option A:**
- If you have a helper script, run it; otherwise use the manual commands below.

**Option B: Manual commands (Windows / Linux / macOS)**
```bash
# Stop any running containers
docker compose down

# Build all images
docker compose build

# Start all services
docker compose up -d

# View logs
docker compose logs -f
```

### Step 5: Wait for Services to Start

**Windows:**
```cmd
REM Wait 30-60 seconds for all services to initialize
timeout /t 30

REM Check service status
docker compose ps
```

**Linux/macOS:**
```bash
# Wait ~30-60 seconds for all services to initialize
sleep 30

# Check service status
docker compose ps
```

Expected output - all services should show "Up" or "healthy":
```
NAME                STATUS
sb_postgres         Up (healthy)
sb_minio            Up
sb_ml_model         Up
sb_user_service     Up
sb_media_service    Up
sb_feed_service     Up
sb_auth_service     Up
sb_api_gateway      Up
```

### Step 6: Verify Services Are Working

**Windows:**
```cmd
verify-communication.bat
verify-postgres.bat
```

**Linux/macOS:**
- Use docker logs or curl via API Gateway endpoints to verify health.
- Example: `docker compose logs -f api-gateway`

---

## Docker Compose Commands Reference

### Starting Services

```bash
# Start all services
docker compose up -d

# Start specific service
docker compose up -d user-service

# Start with logs visible
docker compose up
```

### Stopping Services

```bash
# Stop all services
docker compose stop

# Stop specific service
docker compose stop user-service

# Stop and remove containers (data preserved in volumes)
docker compose down

# Stop and remove everything including volumes (DATA LOSS!)
docker compose down -v
```

### Viewing Logs

```bash
# View all logs
docker compose logs -f

# View specific service logs
docker compose logs -f user-service
docker compose logs -f feed-service

# View last 100 lines
docker compose logs --tail=100 user-service
```

### Checking Status

```bash
# List all containers
docker compose ps

# List all containers with details
docker compose ps -a

# Check resource usage
docker stats
```

### Rebuilding Services

```bash
# Rebuild all services
docker compose build

# Rebuild specific service
docker compose build user-service

# Rebuild without cache (fresh build)
docker compose build --no-cache

# Rebuild and restart
docker compose up -d --build
```

### Accessing Services

```cmd
REM Execute command in container
docker exec -it sb_user_service bash
docker exec -it sb_user_service sh

REM Connect to PostgreSQL
docker exec -it sb_postgres psql -U postgres -d mediadb

REM View environment variables
docker exec sb_user_service env
```

---

## Service URLs (After Starting)

Once services are running, access them at:

### Health Checks
- API Gateway: http://localhost:8080/actuator/health
- User Service: http://localhost:8081/actuator/health
- Media Service: http://localhost:8082/actuator/health
- Feed Service: http://localhost:8083/actuator/health
- Auth Service: http://localhost:8084/actuator/health
- ML Model: http://localhost:5000/health

### Main Endpoints
- API Gateway: http://localhost:8080
- User API: http://localhost:8080/users
- Media API: http://localhost:8080/media
- Feed API: http://localhost:8080/feed
- Auth API: http://localhost:8080/api/auth

### Infrastructure
- PostgreSQL: localhost:5432
- MinIO Console: http://localhost:9001 (admin/minioadmin)
- MinIO API: http://localhost:9000

---

## Troubleshooting

### Docker Desktop Not Running

**Symptoms:**
```
error during connect: This error may indicate that the docker daemon is not running
```

**Solution:**
1. Start Docker Desktop from Start Menu
2. Wait for Docker icon in system tray
3. Try command again

### Port Already in Use

**Symptoms:**
```
Bind for 0.0.0.0:8080 failed: port is already allocated
```

**Solution:**
```cmd
REM Find what's using the port (replace 8080 with your port)
netstat -ano | findstr :8080

REM Kill the process (replace PID with the number from above)
taskkill /PID <PID> /F

REM Or change port in docker-compose.yml
```

### Services Not Starting

**Symptoms:**
Service exits immediately or shows "Exited" status

**Solution:**
```cmd
REM Check logs for errors
docker compose logs user-service

REM Common issues:
REM 1. Database not ready - wait longer
REM 2. Configuration error - check logs
REM 3. Build error - rebuild without cache

docker compose build --no-cache
docker compose up -d
```

### Out of Memory

**Symptoms:**
```
docker: Error response from daemon: OCI runtime create failed
```

**Solution:**
1. Open Docker Desktop
2. Settings → Resources
3. Increase Memory to at least 8GB
4. Apply & Restart
5. Try again

### Build Fails

**Symptoms:**
```
ERROR: failed to solve: process "/bin/sh ..." did not complete successfully
```

**Solution:**
```cmd
REM Clean everything and rebuild
docker compose down
docker system prune -a
docker compose build --no-cache
docker compose up -d
```

### Database Connection Error

**Symptoms:**
```
Connection to postgres:5432 refused
```

**Solution:**
```cmd
REM Ensure PostgreSQL started first
docker compose up -d postgres
timeout /t 10
docker compose up -d user-service media-service auth-service
```

---

## Build Times (First Time)

Expected build times on typical hardware:

| Service | Time | Size |
|---------|------|------|
| PostgreSQL | 1 min | Downloaded |
| MinIO | 30 sec | Downloaded |
| ML Model | 3-5 min | ~1.5 GB (PyTorch) |
| User Service | 2-3 min | Maven dependencies |
| Media Service | 2-3 min | Maven dependencies |
| Feed Service | 2-3 min | Maven dependencies |
| Auth Service | 2-3 min | Maven dependencies |
| API Gateway | 2-3 min | Maven dependencies |

**Total First Build:** ~15-20 minutes

**Subsequent Builds:** ~2-5 minutes (cached layers)

---

## Data Persistence

### What Persists Between Restarts

✅ **PostgreSQL Data** - Stored in Docker volume `social-backend_pgdata`
✅ **MinIO Data** - Stored in Docker volume `social-backend_minio_data`

**To view volumes:**
```cmd
docker volume ls
```

**To backup PostgreSQL:**
```cmd
docker exec sb_postgres pg_dump -U postgres mediadb > backup_$(date +%Y%m%d).sql
```

**To restore PostgreSQL:**
```cmd
type backup.sql | docker exec -i sb_postgres psql -U postgres -d mediadb
```

### What Doesn't Persist

❌ **Service State** - Each restart is fresh
❌ **Logs** - Cleared on container removal
❌ **In-Memory Cache** - Reset on restart

---

## Performance Optimization

### Speed Up Builds

```cmd
REM Use BuildKit (faster builds)
set DOCKER_BUILDKIT=1
set COMPOSE_DOCKER_CLI_BUILD=1
docker compose build
```

### Reduce Resource Usage

```cmd
REM Start only what you need
docker compose up -d postgres minio user-service

REM Stop what you're not using
docker compose stop ml-model
```

### Clean Up Disk Space

```cmd
REM Remove unused images
docker image prune -a

REM Remove unused volumes (CAUTION: DATA LOSS)
docker volume prune

REM Remove everything (CAUTION: COMPLETE RESET)
docker system prune -a --volumes
```

---

## Development Workflow

### Making Code Changes

1. **Edit code** in your IDE
2. **Rebuild specific service:**
   ```cmd
   docker compose build user-service
   docker compose up -d user-service
   ```
3. **Check logs:**
   ```cmd
   docker compose logs -f user-service
   ```

### Hot Reload (Optional)

For faster development, mount source code as volume in docker-compose.yml:

```yaml
volumes:
  - ./user-service/src:/app/src
```

Then rebuild on change or use Spring DevTools.

---

## Production Considerations

### Before Production

- [ ] Change PostgreSQL password
- [ ] Use separate databases per service
- [ ] Enable SSL/TLS
- [ ] Remove exposed ports (keep only API Gateway)
- [ ] Add proper secret management
- [ ] Configure resource limits
- [ ] Set up monitoring
- [ ] Configure backups
- [ ] Use proper logging
- [ ] Add rate limiting

### Example Production docker-compose.yml Changes

```yaml
services:
  postgres:
    environment:
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD}  # From .env file
    # Remove port exposure (internal only)
    # ports:
    #   - "5432:5432"
    
  user-service:
    deploy:
      resources:
        limits:
          cpus: '1'
          memory: 1G
        reservations:
          cpus: '0.5'
          memory: 512M
```

---

## Quick Start Summary

### First Time Setup (Windows)
```cmd
1. Start Docker Desktop
2. cd C:\Users\srika\Desktop\sp\social-full\social-backend
3. rebuild-and-start.bat
4. Wait 5-10 minutes
5. verify-communication.bat
```

### First Time Setup (Linux/macOS)
```bash
# From project root
cd ~/startup/social-backend

# Build and start everything
docker compose up -d --build

# Tail logs for a few key services
docker compose logs -f api-gateway auth-service user-service
```

### Daily Usage (Windows / Linux / macOS)
```bash
# Start
docker compose up -d

# Check
docker compose ps

# Logs
docker compose logs -f

# Stop
docker compose down
```

---

## 🎉 Ready to Run!

Everything is configured and ready. On Linux/macOS, use the docker compose commands above. On Windows, you can run:

```cmd
rebuild-and-start.bat
```

---

## Need Help?

Check these files:
- **COMPLETE_SETUP_STATUS.md** - Overall system status
- **MICROSERVICES_COMMUNICATION.md** - Service communication
- **POSTGRESQL_SETUP.md** - Database configuration
- **QUICK_START.md** - Quick reference

Or check logs:
```cmd
docker compose logs --tail=100 user-service
```
