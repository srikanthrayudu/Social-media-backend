# Health Check Standardization Guide

**Date**: December 23, 2025  
**Issue**: Services had mismatched health check tools (curl vs wget)  
**Solution**: Standardized ALL services to use CURL

## Final Configuration

All services now use **CURL** for health checks in both:
- Containerfile2 (HEALTHCHECK instruction)
- podman-compose2.yml (healthcheck section)

### All Services Now Use CURL:
- ✅ auth-service (port 8084)
- ✅ user-service (port 8081)
- ✅ media-service (port 8082)
- ✅ feed-service (port 8083)
- ✅ comment-service (port 8085) - **UPDATED**
- ✅ social-graph-service (port 8086) - **UPDATED**
- ✅ messaging-service (port 8087) - **UPDATED**
- ✅ api-gateway (port 8080)

## What Changed

### Updated Containerfile2 Files:
1. `comment-service/Containerfile2`
2. `social-graph-service/Containerfile2`
3. `messaging-service/Containerfile2`

**Change Applied:**
```dockerfile
# Before
RUN apt-get update && apt-get install -y wget && rm -rf /var/lib/apt/lists/*
HEALTHCHECK CMD wget --no-verbose --tries=1 --spider http://localhost:8085/actuator/health || exit 1

# After
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*
HEALTHCHECK CMD curl -f http://localhost:8085/actuator/health || exit 1
```

### Updated podman-compose2.yml:
All three services now use:
```yaml
healthcheck:
  test: ["CMD", "curl", "-f", "http://localhost:XXXX/actuator/health"]
  interval: 30s
  timeout: 10s
  retries: 5
  start_period: 60s
```

## How to Apply (Already Done)

The standardization has been applied. If you need to rebuild:

### Option 1: Run the Rebuild Script (Recommended)
```bash
./rebuild-curl-services.sh
```

### Option 2: Manual Rebuild
```bash
# Stop and remove the affected containers
podman rm -f comment-service social-graph-service messaging-service

# Rebuild with the updated Containerfiles
podman-compose -f podman-compose2.yml build comment-service social-graph-service messaging-service

# Start the rebuilt containers
podman-compose -f podman-compose2.yml up -d comment-service social-graph-service messaging-service

# Wait 60 seconds for health checks to pass
sleep 60

# Verify health status
podman ps -a
```

## Verification

Test health checks manually with curl:
```bash
# Comment Service (port 8085)
podman exec comment-service curl -f http://localhost:8085/actuator/health

# Social Graph Service (port 8086)
podman exec social-graph-service curl -f http://localhost:8086/actuator/health

# Messaging Service (port 8087)
podman exec messaging-service curl -f http://localhost:8087/actuator/health
```

Check health status:
```bash
podman inspect comment-service --format='{{.State.Health.Status}}'
podman inspect social-graph-service --format='{{.State.Health.Status}}'
podman inspect messaging-service --format='{{.State.Health.Status}}'
```

Expected output: `healthy` or `starting`

## Prevention

To avoid this in the future:

1. **Standardized on CURL**: All services now use `curl` for health checks
2. **Match Containerfile and Compose**: Health check commands are now consistent between:
   - `Containerfile2` (HEALTHCHECK instruction)
   - `podman-compose2.yml` (healthcheck section)
3. **Template for new services**: Use curl for all future services

## Service Ports Reference

| Service | Port | Health Check Tool |
|---------|------|-------------------|
| auth-service | 8084 | curl |
| user-service | 8081 | curl |
| media-service | 8082 | curl |
| feed-service | 8083 | curl |
| comment-service | 8085 | curl ✓ |
| social-graph-service | 8086 | curl ✓ |
| messaging-service | 8087 | curl ✓ |
| api-gateway | 8080 | curl |

✓ = Recently standardized

## Status After Fix

All services should show as `healthy` after 60-90 seconds:
```bash
podman ps --format "table {{.Names}}\t{{.Status}}"
```

## Troubleshooting

If a service is still unhealthy:

1. **Check service logs**:
   ```bash
   podman logs comment-service
   ```

2. **Check if the service is actually running**:
   ```bash
   podman exec comment-service ps aux
   ```

3. **Test the actuator endpoint**:
   ```bash
   podman exec comment-service curl -v http://localhost:8085/actuator/health
   ```

4. **Verify curl is installed**:
   ```bash
   podman exec comment-service which curl
   ```

## Related Files

- `podman-compose2.yml` - All health checks use curl
- `rebuild-curl-services.sh` - Automated rebuild script
- `comment-service/Containerfile2` - Now uses curl
- `social-graph-service/Containerfile2` - Now uses curl
- `messaging-service/Containerfile2` - Now uses curl

