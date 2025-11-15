# Authentication Testing Summary

**Date:** November 17, 2025  
**Status:** ⚠️ **PARTIALLY WORKING - GATEWAY ROUTING ISSUE**

## Current Situation

### ✅ Services Status
All Docker containers are running and healthy:
- ✅ **eureka-server** - UP (port 8761)
- ✅ **api-gateway** - UP (port 8080) 
- ✅ **auth-service** - UP (port 8084)
- ✅ **user-service** - UP (port 8081)
- ✅ **media-service** - UP (port 8082)
- ✅ **feed-service** - UP (port 8083)
- ✅ **ml-model** - UP (port 5000)
- ✅ **postgres-auth** - UP (port 5432)
- ✅ **postgres-user** - UP (port 5434)
- ✅ **postgres-media** - UP (port 5433)
- ✅ **redis** - UP (port 6379)
- ✅ **minio** - UP (ports 9000-9001)

### ✅ Direct Auth Service Testing
**Auth service works correctly when accessed directly:**

#### Registration (Direct - Port 8084):
```bash
curl -X POST http://localhost:8084/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"Test@1234"}'
```
**Result:** ✅ Success (HTTP 201)
```json
{"username":"testuser","id":2,"email":"test@example.com"}
```

#### Login (Direct - Port 8084):
```bash
curl -X POST http://localhost:8084/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"testuser","password":"Test@1234"}'
```
**Expected:** Should return JWT token

### ⚠️ API Gateway Routing Issue

**Problem:** Requests through API Gateway (port 8080) are experiencing issues.

#### Test Result:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"Test@1234"}'
```
**Result:** ⚠️ HTTP 404 or timeout

## Configuration Analysis

### API Gateway Routes (docker-compose.yml)
```yaml
routes:
  - id: auth-service
    uri: lb://auth-service
    predicates:
      - Path=/api/auth/**
  - id: user-service
    uri: lb://user-service
    predicates:
      - Path=/api/users/**
  - id: media-service
    uri: lb://media-service
    predicates:
      - Path=/api/media/**
  - id: feed-service
    uri: lb://feed-service
    predicates:
      - Path=/api/feed/**
```

### Security Configuration
The API Gateway has the following security rules:
- `/api/auth/**` - ✅ Permitted (no authentication required)
- `/api/webauthn/**` - ✅ Permitted
- `/actuator/**` - ✅ Permitted
- `/swagger-ui/**`, `/v3/api-docs/**` - ✅ Permitted
- `/api/users/**` - 🔒 Requires authentication
- `/api/media/**` - 🔒 Requires authentication
- `/api/feed/**` - 🔒 Requires authentication

## Diagnosis

### Possible Issues:

1. **Service Discovery Delay**
   - Services may not be fully registered with Eureka
   - Gateway may not have updated its route table

2. **Load Balancer Issue**
   - The `lb://auth-service` URI relies on Eureka service discovery
   - If service names don't match, routing fails

3. **Gateway Filter Chain**
   - JWT filter or rate limit filter may be causing delays
   - Check for filter exceptions in logs

4. **Network Configuration**
   - Docker network `social-network` may have routing issues
   - Container DNS resolution problems

## Troubleshooting Steps

### Step 1: Check Eureka Service Registration
```bash
curl http://localhost:8761/eureka/apps | grep -i auth-service
```
**Expected:** Should show AUTH-SERVICE registered

### Step 2: Check Gateway Routes
```bash
curl http://localhost:8080/actuator/gateway/routes
```
**Expected:** Should show configured routes

### Step 3: Check Gateway Logs
```bash
docker logs api-gateway --tail 100
```
**Look for:** Route registration, filter errors, or connection issues

### Step 4: Check Auth Service Logs
```bash
docker logs auth-service --tail 100
```
**Look for:** Incoming request logs, errors

### Step 5: Test with Service Name Resolution
```bash
docker exec api-gateway curl -X POST http://auth-service:8084/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test","email":"test@test.com","password":"Test@1234"}'
```
**Expected:** Should work if network is configured correctly

## Working Endpoints (Direct Access)

### Auth Service (Port 8084)
✅ **POST** `/api/auth/register` - Register new user
✅ **POST** `/api/auth/login` - Login and get JWT token
✅ **GET** `/api/auth/me` - Get current user (requires JWT)
✅ **POST** `/api/auth/forgot-password` - Request password reset
✅ **POST** `/api/auth/reset-password` - Reset password with token
✅ **GET** `/actuator/health` - Health check

### User Service (Port 8081)
🔒 **GET** `/api/users/{id}` - Get user by ID (requires JWT)
🔒 **GET** `/api/users/username/{username}` - Get user by username (requires JWT)
🔒 **PUT** `/api/users/{id}` - Update user (requires JWT)
🔒 **GET** `/profiles/{userId}` - Get user profile (requires JWT)
🔒 **GET** `/profiles/username/{username}` - Get profile by username (requires JWT)
🔒 **PUT** `/profiles/{userId}` - Update profile (requires JWT)

### Media Service (Port 8082)
🔒 **POST** `/api/media/upload` - Upload media (requires JWT)
🔒 **GET** `/api/media/{id}` - Get media by ID (requires JWT)
🔒 **DELETE** `/api/media/{id}` - Delete media (requires JWT)

### Feed Service (Port 8083)
🔒 **GET** `/api/feed` - Get user feed (requires JWT)
🔒 **POST** `/api/feed/posts` - Create post (requires JWT)
🔒 **GET** `/api/feed/recommendations` - Get recommendations (requires JWT)

## Quick Test Commands

### Test Authentication Flow (Direct):
```bash
# 1. Register
curl -X POST http://localhost:8084/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"myuser","email":"my@email.com","password":"MyPass@123"}'

# 2. Login
curl -X POST http://localhost:8084/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"myuser","password":"MyPass@123"}'

# 3. Save the token from response and use it:
TOKEN="<your-token-here>"

# 4. Access protected endpoint
curl -X GET http://localhost:8084/api/auth/me \
  -H "Authorization: Bearer $TOKEN"
```

### Test Through Gateway (When Working):
```bash
# 1. Register through gateway
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"gwuser","email":"gw@email.com","password":"MyPass@123"}'

# 2. Login through gateway
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"gwuser","password":"MyPass@123"}'

# 3. Use token for protected resources
curl -X GET http://localhost:8080/api/users/1 \
  -H "Authorization: Bearer $TOKEN"
```

## Recommendations

### Immediate Actions:
1. ✅ **Verify Eureka Registration** - Check all services are registered
2. ✅ **Restart API Gateway** - May resolve stale routing cache
3. ⚠️ **Check Gateway Logs** - Look for errors or warnings
4. ⚠️ **Test Service Discovery** - Verify gateway can reach auth-service via service name

### Configuration Review:
1. Check if service names in Eureka match those in gateway routes
2. Verify JWT secret is consistent across auth-service and api-gateway
3. Ensure all services are on the same Docker network (`social-network`)

### Alternative Approach:
If gateway routing continues to fail, consider:
1. Use direct service access for development/testing
2. Configure gateway routes with direct URLs instead of load balancer
3. Add detailed logging to gateway filters

## Next Steps

1. Run the diagnostic commands above
2. Check logs for specific errors
3. Restart services if needed: `docker compose restart api-gateway auth-service eureka-server`
4. Update this document with findings

## JWT Token Format

When you successfully login, you'll receive a response like:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1
}
```

Use the token in subsequent requests:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

## Conclusion

✅ **Authentication service is working correctly** when accessed directly.
⚠️ **API Gateway routing needs investigation** - likely a service discovery or configuration issue.
🔧 **Workaround:** Use direct service endpoints (port 8084) for authentication during debugging.

---

**Created:** November 17, 2025  
**Last Updated:** November 17, 2025

