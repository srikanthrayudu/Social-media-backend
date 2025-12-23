# Quick Fix - Services Not Starting

## Problem
podman-compose hangs when starting services due to dependency checks.

## Solution
Use the direct startup script that bypasses podman-compose:

```bash
./start-all-services-direct.sh
```

This script:
- Starts each service individually using `podman run`
- Skips dependency checks that cause hangs
- Uses correct port mappings (8084, 8085, 8086, 8087)
- Applies all DNS and code fixes
- Waits for services and checks health

## Manual Alternative

If the script doesn't work, run these commands:

```bash
# Remove any existing containers
podman rm -f auth-service user-service media-service feed-service comment-service social-graph-service messaging-service api-gateway

# Start auth-service
podman run -d --name auth-service --network social-network -p 8084:8084 \
  -e SPRING_PROFILES_ACTIVE=container \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-auth:5432/authdb \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  -e AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ \
  localhost/social-media-backend_auth-service:latest

# Start user-service
podman run -d --name user-service --network social-network -p 8081:8081 \
  -e SPRING_PROFILES_ACTIVE=container \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-user:5432/userdb \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  -e AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ \
  -e AUTH_SERVICE_URL=http://auth-service:8084 \
  localhost/social-media-backend_user-service:latest

# ... (continue for other services)
```

## Check Status

```bash
podman ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
```

## Check Health

```bash
curl http://localhost:8084/actuator/health  # auth-service
curl http://localhost:8081/actuator/health  # user-service
curl http://localhost:8000/actuator/health  # api-gateway
```

## View Logs

```bash
podman logs -f auth-service
podman logs -f api-gateway
```

## Files
- `start-all-services-direct.sh` - Main startup script (recommended)
- `START_SERVICES_NOW.md` - Detailed guide
- All JARs and images are already rebuilt with fixes

