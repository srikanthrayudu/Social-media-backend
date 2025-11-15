# API Gateway Routing Fix

## Date: November 17, 2025

## Problem Identified

The API Gateway routes were **missing StripPrefix filters**, causing path mismatches between the gateway and backend services. This resulted in 404 errors or incorrect routing.

## Root Cause Analysis

Different microservices use different base path patterns in their controllers:

| Service | Controller Base Path | Expected Path | StripPrefix Value |
|---------|---------------------|---------------|-------------------|
| auth-service | `/api/auth` | `/api/auth/login` | **0** (no strip) |
| webauthn | `/api/webauthn` | `/api/webauthn/register` | **0** (no strip) |
| user-service | `/users` | `/users/123` | **1** (strip `/api`) |
| media-service | `/media/reels` | `/media/reels/upload` | **1** (strip `/api`) |
| feed-service | *empty* | `/feed` | **2** (strip `/api/feed`) |

### Path Flow Examples

#### ✅ Correct Flow (After Fix)

**Auth Service (No StripPrefix):**
- Client: `GET /api/auth/login`
- Gateway: Forwards to `lb://auth-service/api/auth/login`
- Auth Service Controller: `@RequestMapping("/api/auth")` matches ✓

**User Service (StripPrefix=1):**
- Client: `GET /api/users/123`
- Gateway: Strips `/api` → Forwards to `lb://user-service/users/123`
- User Service Controller: `@RequestMapping("/users")` matches ✓

**Feed Service (StripPrefix=2):**
- Client: `GET /api/feed/recommend`
- Gateway: Strips `/api/feed` → Forwards to `lb://feed-service/recommend`
- Feed Service Controller: `@RequestMapping` (empty) with `@GetMapping("/recommend")` matches ✓

#### ❌ Previous Broken Flow (Before Fix)

**User Service (Missing StripPrefix):**
- Client: `GET /api/users/123`
- Gateway: Forwards to `lb://user-service/api/users/123`
- User Service Controller: `@RequestMapping("/users")` expects `/users/123`
- Result: **404 Not Found** ❌

## Changes Made

### 1. Updated `application.yml`

```yaml
routes:
  - id: auth-service
    uri: lb://auth-service
    predicates:
      - Path=/api/auth/**
    # No StripPrefix - auth-service expects /api/auth prefix
    
  - id: webauthn-service
    uri: lb://auth-service
    predicates:
      - Path=/api/webauthn/**
    # No StripPrefix - webauthn expects /api/webauthn prefix
    
  - id: user-service
    uri: lb://user-service
    predicates:
      - Path=/api/users/**
    filters:
      - StripPrefix=1  # Strip /api, forward /users/**
    
  - id: media-service
    uri: lb://media-service
    predicates:
      - Path=/api/media/**
    filters:
      - StripPrefix=1  # Strip /api, forward /media/**
    
  - id: feed-service
    uri: lb://feed-service
    predicates:
      - Path=/api/feed/**
    filters:
      - StripPrefix=2  # Strip /api/feed, forward /**
```

### 2. Updated `application-docker.yml`

Applied the same route configuration with StripPrefix filters for Docker deployment.

### 3. Added WebAuthn Route

Added explicit route for WebAuthn endpoints (`/api/webauthn/**`) which were missing from the original configuration.

## Testing the Fix

### 1. Rebuild the API Gateway

```bash
cd api-gateway
mvn clean package -DskipTests
```

### 2. Rebuild Docker Image (if using Docker)

```bash
docker-compose build api-gateway
docker-compose up -d api-gateway
```

### 3. Test Each Service

#### Test Auth Service (Public)
```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"Test123!"}'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"testuser","password":"Test123!"}'
```

#### Test User Service (Authenticated)
```bash
# Get JWT token from login first
TOKEN="your-jwt-token"

# Get user by ID
curl -X GET http://localhost:8080/api/users/1 \
  -H "Authorization: Bearer $TOKEN"

# Create user
curl -X POST http://localhost:8080/api/users \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"username":"newuser","email":"new@example.com"}'
```

#### Test Media Service (Authenticated)
```bash
TOKEN="your-jwt-token"

# Upload reel
curl -X POST http://localhost:8080/api/media/reels \
  -H "Authorization: Bearer $TOKEN" \
  -F "video=@video.mp4" \
  -F "title=My Reel" \
  -F "description=Description" \
  -F "category=TECH"
```

#### Test Feed Service (Authenticated)
```bash
TOKEN="your-jwt-token"

# Get feed
curl -X GET "http://localhost:8080/api/feed/feed?userId=1&limit=10" \
  -H "Authorization: Bearer $TOKEN"

# Get recommendations
curl -X GET "http://localhost:8080/api/feed/recommend?userId=1&limit=5" \
  -H "Authorization: Bearer $TOKEN"
```

### 4. Check Gateway Routes

```bash
curl http://localhost:8080/actuator/gateway/routes | jq
```

Expected output should show all routes with proper filters.

## Verification Checklist

- [x] Auth service routes work without authentication
- [ ] User service routes require JWT token and work correctly
- [ ] Media service routes require JWT token and work correctly
- [ ] Feed service routes require JWT token and work correctly
- [ ] WebAuthn routes work for registration/authentication
- [ ] 404 errors are resolved
- [ ] Path mismatches are fixed

## Backend Service Reference

### Auth Service
- **Controller**: `com.pm.authservice.controller.AuthController`
- **Base Path**: `@RequestMapping("/api/auth")`
- **Endpoints**: `/register`, `/login`, `/me`, `/forgot-password`, etc.

### User Service
- **Controller**: `com.pm.userservice.domain.user.UserController`
- **Base Path**: `@RequestMapping("/users")`
- **Endpoints**: `/{id}`, `/`, `/{id}/preferences`, etc.

### Media Service
- **Controller**: `com.pm.mediaservice.presentation.MediaController`
- **Base Path**: `@RequestMapping("/media/reels")`
- **Endpoints**: `/`, `/{id}`, `/user/{userId}`, etc.

### Feed Service
- **Controller**: `com.pm.feedservice.application.controller.FeedController`
- **Base Path**: `@RequestMapping` (empty - root level)
- **Endpoints**: `/feed`, `/recommend`, `/interactions`, etc.

## Additional Improvements Made

1. **Added WebAuthn Route**: Separate route for WebAuthn endpoints to support passwordless authentication
2. **Consistent Configuration**: Both `application.yml` and `application-docker.yml` now have identical routing logic
3. **Clear Documentation**: Added comments explaining why each service has different StripPrefix values

## Related Issues

- Path matching in Spring Cloud Gateway
- Service discovery with Eureka
- JWT authentication flow
- CORS configuration

## Next Steps

1. Test all endpoints with real data
2. Monitor gateway logs for any routing errors
3. Update API documentation with correct endpoint paths
4. Add integration tests for gateway routing
5. Consider adding request/response logging for debugging

## References

- Spring Cloud Gateway Documentation: https://docs.spring.io/spring-cloud-gateway/docs/current/reference/html/
- StripPrefix Filter: https://docs.spring.io/spring-cloud-gateway/docs/current/reference/html/#the-stripprefix-gatewayfilter-factory
- API Gateway Configuration: `api-gateway/API_GATEWAY_CONFIGURATION.md`

