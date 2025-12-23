# 🎉 Podman Cleanup Complete!

## Summary

Your entire Podman environment has been **completely cleaned**!

### What Was Removed

✅ **Containers**: 0 (all removed)
✅ **Images**: 163 deleted (including all service images and base images)
✅ **Volumes**: 10 removed (including postgres-auth, postgres-user, postgres-media, redis, minio, mongodb, rabbitmq data)
✅ **Networks**: 2 custom networks removed (social-backend-network, social-media-backend_social-network)
✅ **Cache**: Build cache cleaned

### Disk Space

- Storage directory: `/home/srikanth-r/.local/share/containers` → **776 KB** (completely cleaned)

---

## Current State

```
✅ Containers: 0
✅ Images: 0
✅ Volumes: 0
✅ Networks: 1 (podman default only)
```

Your Podman is now in a **pristine state** - like a fresh install! 🎊

---

## Next Steps

To rebuild and run your services:

### 1. Build All JAR Files (Already Done! ✅)
```bash
bash build-all-services.sh
```

Status: ✅ All 10 services already built successfully

### 2. Build Podman Images and Run Containers
```bash
bash build-and-run-podman.sh
```

This will:
- Create Podman network
- Build images for all 9 services
- Start containers with proper configuration
- Map ports (8080, 8081, 8082, etc.)

### 3. Verify Services
```bash
podman ps
```

---

## Scripts Available

| Script | Purpose |
|--------|---------|
| `build-all-services.sh` | Build JAR files for all services |
| `build-and-run-podman.sh` | Build images and run containers |
| `cleanup-podman.sh` | Clean entire Podman (just ran!) |

---

## Useful Commands

### Check Status
```bash
podman ps              # Running containers
podman ps -a           # All containers
podman images          # All images
podman volume ls       # All volumes
podman network ls      # All networks
```

### View Logs
```bash
podman logs -f <service-name>
```

### Stop/Start Services
```bash
podman stop <service-name>
podman start <service-name>
podman restart <service-name>
```

### Remove Individual Items
```bash
podman rm <container>
podman rmi <image>
podman volume rm <volume>
podman network rm <network>
```

### Cleanup Specific Items
```bash
# Stop all containers
podman stop $(podman ps -q)

# Remove all containers
podman rm $(podman ps -aq)

# Remove all images
podman rmi $(podman images -q)

# Prune everything
podman system prune -af --volumes
```

---

## What About Docker Compose?

If you want to use the existing `podman-compose.yml`:

```bash
# Start all services (databases + backend services)
podman-compose up -d

# Stop all services
podman-compose down

# View logs
podman-compose logs -f
```

---

## Images That Were Removed

### Base Images (will be re-downloaded if needed)
- eclipse-temurin:25-jdk (396 MB)
- eclipse-temurin:21-jre-alpine (207 MB)
- redis:7-alpine (42.2 MB)
- minio/minio:latest (176 MB)
- postgres:16-alpine
- mongo:7-jammy
- rabbitmq:3-management-alpine
- python:3.11-slim
- maven:3.9-eclipse-temurin-25

### Your Service Images
- social-backend/auth-service:latest
- social-backend/user-service:latest
- social-backend/media-service:latest
- social-backend/feed-service:latest
- social-backend/comment-service:latest
- social-backend/social-graph-service:latest
- social-backend/messaging-service:latest
- social-backend/api-gateway:latest
- social-media-backend_* (compose images)

All of these will be rebuilt when you run `build-and-run-podman.sh`

---

## Data Persistence

⚠️ **Important**: All database data was removed (postgres, mongo, redis volumes). When you restart:
- Databases will be empty
- You'll need to re-create users/data
- MinIO buckets will be empty

This is a **fresh start** scenario.

---

## Ready to Deploy?

```bash
# Quick rebuild and deploy
cd /home/srikanth-r/Desktop/social-media-backend
bash build-and-run-podman.sh
```

Or use compose:
```bash
podman-compose up -d
```

---

**Your Podman environment is now completely clean and ready for a fresh deployment!** ✨

