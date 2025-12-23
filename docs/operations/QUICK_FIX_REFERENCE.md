# QUICK REFERENCE - Port and DNS Fixes

## What Was Fixed

### Port Mismatches (4 services)
- auth-service: 8080 → **8084** ✅
- comment-service: 8084 → **8085** ✅  
- social-graph-service: 8085 → **8086** ✅
- messaging-service: 8086 → **8087** ✅

### DNS Issues (2 services)
- auth-service: Kubernetes DNS → Podman DNS ✅
- feed-service: Kubernetes DNS → Podman DNS ✅

### Code Errors (1 service)
- auth-service: EmailVerification null pointer ✅

## Apply Fixes

```bash
./fix-ports-and-restart.sh
```

## Verify After Restart

```bash
# Check all services
curl http://localhost:8084/actuator/health  # auth
curl http://localhost:8081/actuator/health  # user
curl http://localhost:8082/actuator/health  # media
curl http://localhost:8083/actuator/health  # feed
curl http://localhost:8085/actuator/health  # comment
curl http://localhost:8086/actuator/health  # social-graph
curl http://localhost:8087/actuator/health  # messaging
curl http://localhost:8000/actuator/health  # gateway
curl http://localhost:5000/health           # ml-model
```

## Files Changed

1. `podman-compose2.yml` - Port mappings
2. `auth-service/.../EmailVerificationTokenRepository.java`
3. `auth-service/.../EmailVerificationService.java`
4. `auth-service/.../application-container.properties`
5. `feed-service/.../application-container.properties`

## Documentation

- **Complete Details:** `PORT_DNS_COMPLETE_FIX_SUMMARY.md`
- **Port Analysis:** `PORT_DNS_ISSUES_ANALYSIS.md`
- **Container Errors:** `CONTAINER_ERRORS_FIXED.md`

## Status

✅ All issues identified and fixed in code
✅ All JARs rebuilt successfully
✅ All container images rebuilt successfully
❌ Application services need to be started

**Run this command to start services:**
```bash
cd /home/srikanth-r/Desktop/social-media-backend && podman-compose -f podman-compose2.yml up -d
```

See `START_SERVICES_NOW.md` for detailed instructions.

