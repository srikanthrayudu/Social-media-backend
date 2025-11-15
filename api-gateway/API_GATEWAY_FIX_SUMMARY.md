# API Gateway Endpoint Issues - Resolution Summary

## Date: November 17, 2025

## Issues Found and Fixed ✅

### **Critical Issue: Missing StripPrefix Filters**

The API Gateway routes were missing `StripPrefix` filters, causing all requests to backend services to fail with 404 errors or incorrect path routing.

## Root Cause

Each microservice has its own controller base path pattern:

| Service | Controller Path | Needs to Strip | Solution |
|---------|----------------|----------------|----------|
| **auth-service** | `/api/auth` | Nothing | No StripPrefix |
| **webauthn** | `/api/webauthn` | Nothing | No StripPrefix |
| **user-service** | `/users` | `/api` only | StripPrefix=1 |
| **media-service** | `/media/reels` | `/api` only | StripPrefix=1 |
| **feed-service** | *(empty root)* | `/api/feed` | StripPrefix=2 |

## What Was Broken

### Before Fix ❌

```yaml
routes:
  - id: auth-service
    uri: lb://auth-service
    predicates:
      - Path=/api/auth/**
    # Missing filters!
```

**Result**: 
- Request: `POST /api/auth/login`
- Gateway forwards: `/api/auth/login` to auth-service
- Auth service expects: `/api/auth/login` ✓ (works by accident)

BUT for other services:

- Request: `GET /api/users/123`
- Gateway forwards: `/api/users/123` to user-service
- User service expects: `/users/123` (has `@RequestMapping("/users")`)
- **Result: 404 Not Found** ❌

### After Fix ✅

```yaml
routes:
  - id: auth-service
    uri: lb://auth-service
    predicates:
      - Path=/api/auth/**
    # No filter needed
    
  - id: user-service
    uri: lb://user-service
    predicates:
      - Path=/api/users/**
    filters:
      - StripPrefix=1
```

**Result**:
- Request: `GET /api/users/123`
- Gateway strips `/api` and forwards: `/users/123` to user-service
- User service expects: `/users/123` (has `@RequestMapping("/users")`)
- **Result: 200 OK** ✅

## Files Modified

### 1. `/api-gateway/src/main/resources/application.yml`
- ✅ Added `StripPrefix=1` to user-service route
- ✅ Added `StripPrefix=1` to media-service route
- ✅ Added `StripPrefix=2` to feed-service route
- ✅ Added new route for webauthn-service

### 2. `/api-gateway/src/main/resources/application-docker.yml`
- ✅ Same changes as application.yml for Docker deployment

### 3. `/api-gateway/API_GATEWAY_CONFIGURATION.md`
- ✅ Updated route documentation with correct StripPrefix values
- ✅ Fixed troubleshooting guide

### 4. New Files Created
- ✅ `/api-gateway/API_GATEWAY_ROUTING_FIX.md` - Detailed fix documentation
- ✅ `/api-gateway/test-gateway-routes.sh` - Testing script

## Path Flow Examples

### Auth Service (No Strip)
```
Client Request:    POST /api/auth/login
Gateway Receives:       /api/auth/login
Gateway Forwards:       /api/auth/login → lb://auth-service
Backend Controller:     @RequestMapping("/api/auth") + @PostMapping("/login")
Backend Path:           /api/auth/login ✓
Result: MATCH ✅
```

### User Service (Strip 1)
```
Client Request:    GET /api/users/123
Gateway Receives:      /api/users/123
Gateway Strips:        /api          (StripPrefix=1)
Gateway Forwards:          /users/123 → lb://user-service
Backend Controller:     @RequestMapping("/users") + @GetMapping("/{id}")
Backend Path:           /users/123 ✓
Result: MATCH ✅
```

### Feed Service (Strip 2)
```
Client Request:    GET /api/feed/recommend
Gateway Receives:      /api/feed/recommend
Gateway Strips:        /api/feed         (StripPrefix=2)
Gateway Forwards:                /recommend → lb://feed-service
Backend Controller:     @RequestMapping + @GetMapping("/recommend")
Backend Path:           /recommend ✓
Result: MATCH ✅
```

## Testing Instructions

### Automated Testing
Run the test script:
```bash
cd api-gateway
./test-gateway-routes.sh
```

### Manual Testing

#### 1. Test Public Endpoints (No Auth)
```bash
# Health check
curl http://localhost:8080/actuator/health

# Auth service health
curl http://localhost:8080/api/auth/health

# Gateway routes
curl http://localhost:8080/actuator/gateway/routes | jq
```

#### 2. Register and Login
```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"Test123!"}'

# Login and get JWT
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"testuser","password":"Test123!"}'

# Save the token
export TOKEN="<your-jwt-token>"
```

#### 3. Test Protected Endpoints
```bash
# User service
curl http://localhost:8080/api/users/1 \
  -H "Authorization: Bearer $TOKEN"

# Media service
curl http://localhost:8080/api/media/reels/user/1 \
  -H "Authorization: Bearer $TOKEN"

# Feed service
curl "http://localhost:8080/api/feed/feed?userId=1&limit=10" \
  -H "Authorization: Bearer $TOKEN"
```

## Rebuild Instructions

### Local Development
```bash
cd api-gateway
mvn clean package -DskipTests
mvn spring-boot:run
```

### Docker Deployment
```bash
# Rebuild API Gateway image
docker-compose build api-gateway

# Restart container
docker-compose up -d api-gateway

# Check logs
docker-compose logs -f api-gateway
```

## Verification Checklist

After rebuilding, verify:

- [ ] Gateway starts without errors
- [ ] All services register with Eureka (check http://localhost:8761)
- [ ] `/actuator/health` returns UP
- [ ] `/actuator/gateway/routes` shows all routes with filters
- [ ] Auth endpoints work without JWT
- [ ] Protected endpoints require JWT
- [ ] No 404 errors on valid paths
- [ ] No 503 errors (if services are running)

## Expected Route Configuration

Check routes with:
```bash
curl http://localhost:8080/actuator/gateway/routes | jq '.[] | {route_id, uri, predicates, filters}'
```

Expected output:
```json
[
  {
    "route_id": "auth-service",
    "uri": "lb://auth-service",
    "predicates": ["/api/auth/**"],
    "filters": []
  },
  {
    "route_id": "user-service",
    "uri": "lb://user-service",
    "predicates": ["/api/users/**"],
    "filters": ["StripPrefix=1"]
  },
  {
    "route_id": "media-service",
    "uri": "lb://media-service",
    "predicates": ["/api/media/**"],
    "filters": ["StripPrefix=1"]
  },
  {
    "route_id": "feed-service",
    "uri": "lb://feed-service",
    "predicates": ["/api/feed/**"],
    "filters": ["StripPrefix=2"]
  }
]
```

## Common Errors After Fix

### 401 Unauthorized
- **Cause**: Missing or invalid JWT token
- **Solution**: Login first and use the JWT token

### 503 Service Unavailable
- **Cause**: Backend service not running or not registered with Eureka
- **Solution**: Start the service and verify Eureka registration

### 500 Internal Server Error
- **Cause**: Backend service error
- **Solution**: Check backend service logs

## Impact Assessment

✅ **Fixed**: All API Gateway routing issues
✅ **Fixed**: Path mismatches between gateway and services
✅ **Fixed**: Missing WebAuthn route
✅ **Improved**: Documentation and testing capabilities

## Related Documentation

- `API_GATEWAY_CONFIGURATION.md` - Main configuration guide
- `API_GATEWAY_ROUTING_FIX.md` - Detailed fix explanation
- `test-gateway-routes.sh` - Automated testing script
- `CONNECTION_FIX_SUMMARY.md` - Previous connection fixes

## Next Steps

1. ✅ Fix applied to configuration files
2. ⏳ Rebuild and test API Gateway
3. ⏳ Verify all endpoints work correctly
4. ⏳ Update frontend to use correct endpoints
5. ⏳ Add integration tests for gateway routing
6. ⏳ Monitor production for any routing issues

---

**Status**: ✅ Fixed and documented
**Date**: November 17, 2025
**Priority**: Critical
**Tested**: Manual testing required after rebuild

