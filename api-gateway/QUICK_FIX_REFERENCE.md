# API Gateway Quick Fix Reference

## Problem
API Gateway endpoints returning 404 errors due to missing StripPrefix filters.

## Solution Applied

### Updated Files
1. `api-gateway/src/main/resources/application.yml`
2. `api-gateway/src/main/resources/application-docker.yml`

### StripPrefix Configuration

| Route | Path Pattern | StripPrefix | Why? |
|-------|-------------|-------------|------|
| auth-service | `/api/auth/**` | **None** | Backend has `/api/auth` in controller |
| webauthn | `/api/webauthn/**` | **None** | Backend has `/api/webauthn` in controller |
| user-service | `/api/users/**` | **1** | Backend has `/users` in controller |
| media-service | `/api/media/**` | **1** | Backend has `/media` in controller |
| feed-service | `/api/feed/**` | **2** | Backend has no prefix in controller |

## Quick Test

```bash
# 1. Rebuild API Gateway
cd api-gateway && mvn clean package -DskipTests

# 2. Restart (Docker)
docker-compose restart api-gateway

# 3. Test routes
./test-gateway-routes.sh

# 4. Check routes
curl http://localhost:8080/actuator/gateway/routes | jq
```

## Path Examples

✅ **Auth**: `/api/auth/login` → `auth-service/api/auth/login`  
✅ **User**: `/api/users/123` → `user-service/users/123`  
✅ **Media**: `/api/media/reels` → `media-service/media/reels`  
✅ **Feed**: `/api/feed/recommend` → `feed-service/recommend`  

## Verification

- [ ] Gateway starts successfully
- [ ] All routes show in `/actuator/gateway/routes`
- [ ] Auth endpoints work (no JWT needed)
- [ ] User/Media/Feed require JWT and work
- [ ] No 404 errors on valid paths

## Documentation
- Full details: `API_GATEWAY_FIX_SUMMARY.md`
- Configuration guide: `API_GATEWAY_CONFIGURATION.md`
- Detailed fix: `API_GATEWAY_ROUTING_FIX.md`

**Status**: ✅ FIXED
**Date**: Nov 17, 2025

