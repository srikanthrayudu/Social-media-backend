# Messaging Service Healthcheck Fix

## Date: November 26, 2025

## Issue
The messaging-service was showing as `unhealthy` in Docker, while media-service had recovered and was showing as healthy.

## Root Cause
The docker-compose.yml had a healthcheck configuration mismatch:
- The messaging-service Dockerfile installs **wget** for healthchecks
- The docker-compose.yml healthcheck was trying to use **curl**
- This caused the healthcheck to fail with: `exec: "curl": executable file not found in $PATH`

## Solution
Updated the docker-compose.yml healthcheck configuration for messaging-service to use `wget` instead of `curl`:

### Before:
```yaml
healthcheck:
  test: ["CMD", "curl", "-f", "http://localhost:8087/actuator/health"]
  interval: 30s
  timeout: 10s
  retries: 5
  start_period: 60s
```

### After:
```yaml
healthcheck:
  test: ["CMD", "wget", "--no-verbose", "--tries=1", "--spider", "http://localhost:8087/actuator/health"]
  interval: 30s
  timeout: 10s
  retries: 5
  start_period: 60s
```

## Commands Used
```bash
# Update the docker-compose.yml file (done via file edit)

# Recreate the container to apply new healthcheck configuration
cd /home/srikanth/startup/social-backend
docker compose up -d messaging-service

# Wait for healthcheck to pass (60s start period + 30s interval)
sleep 70

# Verify all services are healthy
docker ps --format "{{.Names}} - {{.Status}}" | sort
```

## Result
All services are now healthy:
- ✅ api-gateway - Up 2 hours (healthy)
- ✅ auth-service - Up 2 hours (healthy)
- ✅ eureka-server - Up 2 hours (healthy)
- ✅ feed-service - Up 46 minutes (healthy)
- ✅ **media-service - Up 43 minutes (healthy)**
- ✅ **messaging-service - Up 6 minutes (healthy)**
- ✅ ml-model - Up 2 hours (healthy)
- ✅ mongodb - Up 2 hours (healthy)
- ✅ minio - Up 2 hours (healthy)
- ✅ postgres-auth - Up 2 hours (healthy)
- ✅ postgres-media - Up 2 hours (healthy)
- ✅ postgres-user - Up 2 hours (healthy)
- ✅ rabbitmq - Up 14 minutes (healthy)
- ✅ redis - Up 2 hours (healthy)
- ✅ user-service - Up 30 minutes (healthy)

## Key Learnings
1. **Docker Compose restart vs recreate**: Using `docker compose restart` does NOT reload healthcheck configurations. Always use `docker compose up -d <service>` to apply healthcheck changes.

2. **Healthcheck tool consistency**: Ensure the healthcheck command in docker-compose.yml matches the tools installed in the Dockerfile:
   - messaging-service Dockerfile: installs `wget` → use `wget` in healthcheck
   - media-service Dockerfile: installs `curl` → use `curl` in healthcheck

3. **Debugging healthchecks**: Use `docker inspect <container> --format='{{json .State.Health}}' | python3 -m json.tool` to see detailed healthcheck logs and failure reasons.

## Related Files
- `/home/srikanth/startup/social-backend/docker-compose.yml` - Updated healthcheck configuration
- `/home/srikanth/startup/social-backend/messaging-service/Dockerfile` - Contains wget installation
- `/home/srikanth/startup/social-backend/media-service/Dockerfile` - Contains curl installation

