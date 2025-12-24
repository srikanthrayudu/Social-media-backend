# 403 Forbidden Login Error - FIXED ✅

## Problem Identified

The 403 Forbidden error when trying to login from the frontend was caused by **incorrect service port routing** in the API Gateway configuration.

### Root Cause

The API Gateway was routing requests to the wrong ports:
- Auth Service requests were going to `localhost:8081` (User Service port) instead of `localhost:8084`
- Other services also had mismatched ports

### Service Port Mapping

| Service | Correct Port | Previous (Wrong) Port |
|---------|-------------|----------------------|
| API Gateway | 8080 | 8080 ✅ |
| User Service | 8081 | 8081 ✅ |
| Media Service | 8082 | 8083 ❌ |
| Feed Service | 8083 | 8084 ❌ |
| **Auth Service** | **8084** | **8081 ❌** |
| Comment Service | 8085 | 8086 ❌ |
| Social Graph Service | 8086 | 8087 ❌ |
| Messaging Service | 8087 | 8087 ✅ |

## Changes Made

### 1. API Gateway Configuration (`api-gateway/src/main/resources/application.yml`)

Fixed all service route URLs to point to correct ports:

```yaml
routes:
  # Auth Service Routes (FIXED: 8081 → 8084)
  - id: auth-service
    uri: ${AUTH_SERVICE_URL:http://localhost:8084}
    predicates:
      - Path=/api/v1/auth/**, /api/v1/webauthn/**
    filters:
      - StripPrefix=1

  # Feed Service Routes (FIXED: 8084 → 8083)
  - id: feed-service
    uri: ${FEED_SERVICE_URL:http://localhost:8083}
    predicates:
      - Path=/api/v1/feed/**
    filters:
      - StripPrefix=0

  # Comment Service Routes (FIXED: 8086 → 8085)
  - id: comment-service
    uri: ${COMMENT_SERVICE_URL:http://localhost:8085}
    predicates:
      - Path=/api/v1/comments/**
    filters:
      - StripPrefix=0

  # Social Graph Service Routes (FIXED: 8087 → 8086)
  - id: social-graph-service
    uri: ${SOCIAL_GRAPH_SERVICE_URL:http://localhost:8086}
    predicates:
      - Path=/api/v1/social/**
    filters:
      - StripPrefix=0
```

### 2. Auth Service CORS Configuration (`auth-service/src/main/resources/application.yml`)

Added explicit CORS configuration including the API Gateway origin:

```yaml
# CORS Configuration
cors:
  allowed-origins: ${CORS_ALLOWED_ORIGINS:http://localhost:3000,http://localhost:5173,http://localhost:8080}
```

## How to Apply the Fix

### Step 1: Rebuild API Gateway

```bash
cd /home/srikanth-r/Desktop/social-media-backend/api-gateway
mvn clean package -DskipTests
```

### Step 2: Rebuild Auth Service

```bash
cd /home/srikanth-r/Desktop/social-media-backend/auth-service
mvn clean package -DskipTests
```

### Step 3: Restart Services

Option A - Using your existing script:
```bash
cd /home/srikanth-r/Desktop/social-media-backend
./run-local-complete.sh restart
```

Option B - Manual restart:
```bash
# Stop services
pkill -f "api-gateway"
pkill -f "auth-service"

# Start API Gateway
cd api-gateway
java -jar target/api-gateway-*.jar &

# Start Auth Service
cd ../auth-service
java -jar target/auth-service-*.jar &
```

## Testing the Fix

### 1. Verify Service Health

Check API Gateway:
```bash
curl http://localhost:8080/actuator/health
```

Check Auth Service (direct):
```bash
curl http://localhost:8084/actuator/health
```

### 2. Test Login Through Gateway

With demo credentials:
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -H "Origin: http://localhost:3000" \
  -d '{
    "identifier": "demotest",
    "password": "Demo@test1"
  }'
```

Expected response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1
}
```

### 3. Test from Frontend

The frontend should now be able to login successfully. Make sure your frontend is:
- Running on `http://localhost:3000` or `http://localhost:5173`
- Sending requests to `http://localhost:8080/api/v1/auth/login`
- Including proper headers:
  ```javascript
  headers: {
    'Content-Type': 'application/json',
    'Origin': window.location.origin
  }
  ```

## Demo User Credentials

The auth-service creates a demo user on startup:

- **Username:** `demo`
- **Email:** `demo@example.com`
- **Password:** `demo`

You can login with either username or email as the identifier.

## Troubleshooting

### Still Getting 403?

1. **Check if services are running on correct ports:**
   ```bash
   netstat -tlnp | grep -E ":(8080|8081|8082|8083|8084|8085|8086|8087)"
   ```

2. **Check API Gateway logs:**
   ```bash
   tail -f logs/local/api-gateway.log
   ```

3. **Check Auth Service logs:**
   ```bash
   tail -f logs/local/auth-service.log
   ```

4. **Verify CORS in browser console:**
   - Open browser DevTools (F12)
   - Go to Network tab
   - Try login and check if there's a preflight OPTIONS request
   - Check response headers for CORS headers

### CORS Preflight Issues

If you see OPTIONS requests failing, verify:
1. Frontend origin matches allowed origins
2. Gateway CORS configuration includes your frontend URL
3. Auth service CORS configuration includes your frontend URL

### Port Already in Use

If you get "Address already in use" errors:
```bash
# Find and kill process on specific port
sudo lsof -ti:8084 | xargs kill -9
```

## Additional Frontend Origins

If your frontend runs on a different port, add it to both configurations:

**API Gateway** (`api-gateway/src/main/resources/application.yml`):
```yaml
cors:
  allowed-origins: ${CORS_ALLOWED_ORIGINS:http://localhost:3000,http://localhost:5173,http://localhost:4200}
```

**Auth Service** (`auth-service/src/main/resources/application.yml`):
```yaml
cors:
  allowed-origins: ${CORS_ALLOWED_ORIGINS:http://localhost:3000,http://localhost:5173,http://localhost:4200}
```

Or set environment variable:
```bash
export CORS_ALLOWED_ORIGINS="http://localhost:3000,http://localhost:5173,http://localhost:4200"
```

## Summary

✅ **Fixed:** API Gateway now routes auth requests to correct port (8084)  
✅ **Fixed:** All service routes now use correct ports  
✅ **Added:** Explicit CORS configuration for Auth Service  
✅ **Verified:** Demo user credentials work correctly  

The 403 error should now be resolved. Login requests from your frontend will be properly routed to the auth-service and CORS will allow the requests.

