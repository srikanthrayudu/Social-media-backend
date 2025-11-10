# API Gateway Connection Verification Checklist

## Quick Status Check

Run this command to verify all services are running:
```cmd
check-services-status.bat
```

Expected services on these ports:
- ✅ Eureka Server: 8761
- ✅ API Gateway: 8080  
- ✅ User Service: 8081
- ✅ Media Service: 8082
- ✅ Feed Service: 8083
- ✅ Auth Service: 8084

## Connection Tests

### 1. Eureka Service Discovery
**URL:** http://localhost:8761

**Expected:** Web UI showing all registered services:
- API-GATEWAY
- AUTH-SERVICE
- USER-SERVICE
- MEDIA-SERVICE
- FEED-SERVICE

### 2. API Gateway Health
```cmd
curl http://localhost:8080/actuator/health
```
**Expected:** `{"status":"UP"}`

### 3. Gateway Routes
```cmd
curl http://localhost:8080/actuator/gateway/routes
```
**Expected:** JSON array with 5 route configurations
**Expected:** JSON array with 4 route configurations (auth, user, media, feed)
### 4. Authentication Flow
**Step 1 - Login (Public):**
```cmd
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d "{\"username\":\"demo\",\"password\":\"demo\"}"
```
**Expected:** JSON with `token` field

**Step 2 - Access Protected Resource:**
```cmd
curl -H "Authorization: Bearer YOUR_TOKEN" http://localhost:8080/api/users/profile
```
**Expected:** 200 OK with user data

**Step 3 - Without Token (Should Fail):**
```cmd
curl http://localhost:8080/api/users/profile
```
**Expected:** 401 Unauthorized

## Configuration Verification

### JWT Secret Synchronization
Both services must use the same JWT secret:

**Auth Service:** `AUTH_JWT_SECRET` environment variable
**API Gateway:** `JWT_SECRET` environment variable

**Default value (dev only):** 
```
a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ
```

### Route Mapping Verification
| Request Path | Should Route To | Expected Behavior |
|-------------|-----------------|-------------------|
| `/api/auth/login` | auth-service | Public - no token needed |
| `/api/users/profile` | user-service | Protected - token required |
| `/api/media/upload` | media-service | Protected - token required |
| `/api/feed/posts` | feed-service | Protected - token required |
| `/api/messages/chat` | messaging-service | Protected - token required |
| `/swagger-ui.html` | api-gateway | Public |

## Common Issues
**Note:** Messaging service is not included as it's not fully developed yet.


### ❌ 503 Service Unavailable
**Cause:** Target service not registered with Eureka
**Fix:** 
1. Check service is running on expected port
2. Verify Eureka URL in service config
3. Wait 30 seconds for registration
4. Check Eureka dashboard

### ❌ 401 Unauthorized (Unexpected)
**Cause:** JWT secret mismatch
**Fix:**
1. Check JWT_SECRET in docker-compose.yml for api-gateway
2. Check AUTH_JWT_SECRET in docker-compose.yml for auth-service  
3. Ensure both values are identical
4. Restart both services

### ❌ 404 Not Found
**Cause:** Route path mismatch
**Fix:**
1. Verify request uses `/api/{service}/**` pattern
2. Check route configuration in application.yml
3. Verify StripPrefix=2 is set correctly

### ❌ CORS Error (Browser)
**Cause:** CORS configuration issue
**Fix:** Update SecurityConfig.java corsConfigurationSource() method

## Files Modified

✅ api-gateway/src/main/resources/application.yml
✅ api-gateway/src/main/resources/application-docker.yml
✅ api-gateway/src/main/java/com/pm/apigateway/config/SecurityConfig.java
✅ docker-compose.yml (api-gateway environment)
✅ docker-compose.yml (auth-service environment)
✅ check-services-status.bat

## Critical Configuration Points

### 1. JWT Secret (MUST MATCH)
```yaml
# api-gateway/application.yml
security:
  jwt:
    secret: ${JWT_SECRET:default-value}
```

```yaml
# docker-compose.yml - api-gateway
environment:
  - JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ
```

```yaml
# docker-compose.yml - auth-service  
environment:
  - AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ
```

### 2. Eureka Configuration
```yaml
# Local Development
eureka:
  client:
    serviceUrl:
      defaultZone: http://localhost:8761/eureka/
```

```yaml
# Docker Deployment
eureka:
  client:
    serviceUrl:
      defaultZone: http://eureka-server:8761/eureka/
```

### 3. Route Patterns
All routes use: `/api/{service}/**` → strips 2 prefixes → forwards to `/{remaining-path}`

Example:
- Request: `/api/users/profile/123`
- Strips: `/api/users` (2 segments)
- Forwards to: `http://user-service/profile/123`

## Success Indicators

✅ All services show "UP" status in Eureka
✅ Gateway health check returns 200 OK
✅ Login returns JWT token
✅ Protected endpoints accept valid JWT tokens
✅ Protected endpoints reject requests without tokens
✅ All service routes return expected responses (not 404)
✅ No JWT validation errors in logs

## Next Steps After Verification

1. ✅ Basic connectivity verified
2. ⏳ Add messaging service route when fully developed
3. ⏳ Add integration tests
4. ⏳ Configure production secrets
5. ⏳ Enable HTTPS/SSL
6. ⏳ Add monitoring and alerting
7. ⏳ Implement circuit breakers
8. ⏳ Set up distributed tracing

## Documentation Links

- [API Gateway Configuration Guide](./API_GATEWAY_CONFIGURATION.md) - Comprehensive guide
- [Connection Fix Summary](./CONNECTION_FIX_SUMMARY.md) - Detailed changes made
- [README](./README.md) - Quick start guide

---

**Last Updated:** November 8, 2025
**Status:** ✅ All Critical Issues Resolved

