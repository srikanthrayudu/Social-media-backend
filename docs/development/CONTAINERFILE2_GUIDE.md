# 🐳 Podman Compose 2 - Local JAR Deployment

## Overview

This setup uses **Containerfile2** for each service and **podman-compose2.yml** to deploy your entire social media backend using **pre-built JAR files**.

### Key Features

✅ **Pre-built JARs** - Build JARs locally once, reuse for multiple deployments
✅ **Lightweight Images** - Uses `eclipse-temurin:21-jre-alpine` (smaller than JDK)
✅ **Fast Rebuilds** - Only copies JAR files, no Maven compilation in Docker
✅ **Complete Stack** - Includes all infrastructure (PostgreSQL, Redis, MinIO, MongoDB, RabbitMQ)
✅ **Health Checks** - Automatic dependency management with health checks
✅ **Signed URLs** - Media service configured with MinIO presigned URLs

---

## Architecture

```
┌─────────────────────────────────────────────────┐
│          Infrastructure Services                 │
├─────────────────────────────────────────────────┤
│ PostgreSQL (Auth, User, Media) | MongoDB        │
│ Redis | MinIO | RabbitMQ                        │
└─────────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────┐
│           Backend Microservices                  │
├─────────────────────────────────────────────────┤
│ Auth (8080)     | User (8081)    | Media (8082) │
│ Feed (8083)     | Comment (8084) | Graph (8085) │
│ Messaging (8086)                                 │
└─────────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────┐
│              API Gateway (8000)                  │
└─────────────────────────────────────────────────┘
```

---

## Quick Start

### Step 1: Build JAR Files

```bash
bash build-all-services.sh
```

This builds all 10 microservices (8 production services + 2 testing):
- ✅ api-gateway
- ✅ auth-service
- ✅ user-service
- ✅ media-service
- ✅ feed-service
- ✅ comment-service
- ✅ social-graph-service
- ✅ messaging-service
- ✅ content-generator-testing (optional - not in compose2)
- ✅ content-viewer-testing (optional - not in compose2)

### Step 2: Deploy with Podman Compose

```bash
bash deploy-compose2.sh
```

Or manually:

```bash
# Build images from local JARs
podman-compose -f podman-compose2.yml build

# Start all services
podman-compose -f podman-compose2.yml up -d
```

### Step 3: Verify Deployment

```bash
# Check all containers
podman ps

# Check logs
podman-compose -f podman-compose2.yml logs -f

# Test health
curl http://localhost:8080/actuator/health  # Auth Service
curl http://localhost:8081/actuator/health  # User Service
curl http://localhost:8000/health           # API Gateway
```

---

## File Structure

```
social-media-backend/
├── auth-service/
│   ├── Containerfile           # Original (multi-stage build)
│   ├── Containerfile2          # New (uses pre-built JAR) ✨
│   └── target/
│       └── auth-service-0.0.1-SNAPSHOT.jar
├── user-service/
│   ├── Containerfile2          # ✨
│   └── target/
│       └── user-service-0.0.1-SNAPSHOT.jar
├── media-service/
│   ├── Containerfile2          # ✨ (with FFmpeg)
│   └── target/
│       └── media-service-0.0.1-SNAPSHOT.jar
├── ... (same for feed, comment, social-graph, messaging, api-gateway)
│
├── content-generator-testing/  # Testing only - not in compose2
├── content-viewer-testing/     # Testing only - not in compose2
│
├── podman-compose.yml          # Original
├── podman-compose2.yml         # New (uses Containerfile2) ✨
├── deploy-compose2.sh          # Deployment script ✨
└── CONTAINERFILE2_GUIDE.md     # This file ✨
```

---

## Containerfile2 Details

Each `Containerfile2` follows this pattern:

```dockerfile
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copy pre-built JAR from local target/ directory
COPY target/<service-name>-0.0.1-SNAPSHOT.jar app.jar

EXPOSE <port>

ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

### Special Cases

**Media Service:**
- Includes FFmpeg: `RUN apk add --no-cache ffmpeg`
- More memory: `ENV JAVA_OPTS="-Xms512m -Xmx1g"`

---

## Service Configuration

### Port Mapping

| Service | Port | Purpose |
|---------|------|---------|
| PostgreSQL (Auth) | 5432 | Auth database |
| PostgreSQL (User) | 5433 | User database |
| PostgreSQL (Media) | 5434 | Media database |
| Redis | 6379 | Cache & sessions |
| MinIO | 9000 | S3-compatible storage |
| MinIO Console | 9001 | Web UI |
| MongoDB | 27017 | Document storage |
| RabbitMQ | 5672 | Message broker |
| RabbitMQ Management | 15672 | Web UI |
| Auth Service | 8080 | Authentication |
| User Service | 8081 | User management |
| Media Service | 8082 | Media handling |
| Feed Service | 8083 | Content feed |
| Comment Service | 8084 | Comments |
| Social Graph Service | 8085 | Relationships |
| Messaging Service | 8086 | Direct messages |
| API Gateway | 8000 | Main entry point |

### Environment Variables

All services share these common configs:

```yaml
SPRING_PROFILES_ACTIVE: container
AUTH_JWT_SECRET: <shared-secret>
REDIS_HOST: redis
RABBITMQ_HOST: rabbitmq
```

**Media Service Specific:**
```yaml
MEDIA_S3_SIMULATE: "false"
MEDIA_S3_ENDPOINT: http://minio:9000
MEDIA_S3_ACCESS_KEY: minioadmin
MEDIA_S3_SECRET_KEY: minioadmin
```

---

## Commands Reference

### Build & Deploy

```bash
# Build all JAR files
bash build-all-services.sh

# Deploy everything
bash deploy-compose2.sh

# Or step by step:
podman-compose -f podman-compose2.yml build
podman-compose -f podman-compose2.yml up -d
```

### Management

```bash
# View all containers
podman-compose -f podman-compose2.yml ps

# View logs (all services)
podman-compose -f podman-compose2.yml logs -f

# View logs (specific service)
podman-compose -f podman-compose2.yml logs -f auth-service

# Restart a service
podman-compose -f podman-compose2.yml restart user-service

# Stop all
podman-compose -f podman-compose2.yml down

# Stop all and remove volumes
podman-compose -f podman-compose2.yml down -v
```

### Rebuild Single Service

```bash
# After changing code and rebuilding JAR
cd <service-directory>
mvn clean package -DskipTests

# Rebuild and redeploy just that service
cd ..
podman-compose -f podman-compose2.yml up -d --build <service-name>
```

### Testing

```bash
# Health checks
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health

# MinIO health
curl http://localhost:9000/minio/health/live

# RabbitMQ management UI
open http://localhost:15672  # user: guest, pass: guest

# MinIO console
open http://localhost:9001   # user: minioadmin, pass: minioadmin
```

---

## Advantages of Containerfile2

### vs Containerfile (Original)

| Feature | Containerfile | Containerfile2 |
|---------|--------------|----------------|
| Build location | Inside container | Local machine |
| Build cache | Docker layers | Maven .m2 cache |
| Build speed | Slower (downloads deps) | Faster (reuses deps) |
| Image size | Larger (includes build) | Smaller (JRE only) |
| Flexibility | Self-contained | Requires pre-built JAR |
| CI/CD | Better for CI | Better for local dev |

### When to Use Each

**Use Containerfile (multi-stage):**
- ✅ CI/CD pipelines
- ✅ Building from source in container
- ✅ No local Java/Maven required
- ✅ Reproducible builds

**Use Containerfile2 (pre-built JAR):**
- ✅ Local development
- ✅ Fast iteration cycles
- ✅ Smaller final images
- ✅ Better local caching

---

## Troubleshooting

### JAR Not Found

```bash
Error: COPY failed: file not found in build context
```

**Solution:** Build JARs first
```bash
bash build-all-services.sh
```

### Service Won't Start

```bash
# Check logs
podman-compose -f podman-compose2.yml logs <service-name>

# Check database connection
podman exec -it postgres-auth psql -U postgres -d authdb
```

### Port Already in Use

```bash
Error: failed to expose port 8080
```

**Solution:** Stop conflicting services
```bash
# Find process using port
sudo lsof -i :8080

# Or stop old containers
podman stop $(podman ps -q)
```

### Out of Memory

```bash
# Increase memory for specific service in podman-compose2.yml
environment:
  JAVA_OPTS: "-Xms512m -Xmx1g"
```

### Rebuild Everything Clean

```bash
# Clean Podman
bash cleanup-podman.sh

# Rebuild JARs
bash build-all-services.sh

# Deploy fresh
bash deploy-compose2.sh
```

---

## Development Workflow

### 1. Make Code Changes

```bash
cd <service-directory>
# Edit code
vim src/main/java/...
```

### 2. Build JAR

```bash
mvn clean package -DskipTests
```

### 3. Rebuild & Redeploy Service

```bash
cd ..
podman-compose -f podman-compose2.yml up -d --build <service-name>
```

### 4. View Logs

```bash
podman-compose -f podman-compose2.yml logs -f <service-name>
```

---

## Performance Tips

### 1. Use Named Volumes

Already configured in `podman-compose2.yml`:
```yaml
volumes:
  postgres-auth-data:
  redis-data:
  minio-data:
```

### 2. Optimize Java Memory

Adjust per service needs:
- Small services: `-Xms256m -Xmx512m`
- Media service: `-Xms512m -Xmx1g`

### 3. Enable Health Checks

Already configured for infrastructure services. They prevent dependent services from starting too early.

### 4. Use Build Cache

Podman caches layers. Only JARs are rebuilt when you run:
```bash
podman-compose -f podman-compose2.yml build
```

---

## Production Considerations

### ⚠️ This setup is optimized for LOCAL DEVELOPMENT

For production, consider:

1. **Security**
   - Change default passwords
   - Use secrets management
   - Enable TLS/SSL
   - Configure firewalls

2. **Scalability**
   - Use Kubernetes instead
   - Horizontal pod autoscaling
   - Load balancers

3. **Monitoring**
   - Prometheus + Grafana
   - Centralized logging
   - Distributed tracing

4. **Database**
   - Managed PostgreSQL
   - Database replication
   - Automated backups

5. **Storage**
   - S3 instead of MinIO
   - CDN for media
   - Backup strategies

---

## Comparison with Other Methods

### Method 1: podman-compose.yml (Original)
- Uses multi-stage Containerfile
- Builds everything in container
- Good for CI/CD

### Method 2: podman-compose2.yml (This)
- Uses pre-built JARs
- Fast local development
- Smaller images

### Method 3: Kubernetes
- Production-grade
- Auto-scaling
- Complex setup

### Method 4: Individual Containers
- Maximum control
- Manual networking
- More commands

**Recommendation:** Use **Method 2 (Containerfile2)** for local development! 🚀

---

## Summary

✅ **Created:** 9 Containerfile2 files (one per service)
✅ **Created:** podman-compose2.yml (complete stack)
✅ **Created:** deploy-compose2.sh (automated deployment)
✅ **Features:** Pre-built JARs, health checks, signed URLs, complete infrastructure

### Next Steps

```bash
# 1. Build JARs (if not done)
bash build-all-services.sh

# 2. Deploy everything
bash deploy-compose2.sh

# 3. Access services
curl http://localhost:8000/health
```

**You're ready to develop! 🎉**

