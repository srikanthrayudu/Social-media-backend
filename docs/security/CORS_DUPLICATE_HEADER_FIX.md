# CORS Duplicate Header Fix

## Issue
Error: `The 'Access-Control-Allow-Origin' header contains multiple values 'http://localhost:5173, http://localhost:5173', but only one is allowed.`

## Root Cause
CORS was configured in **two places**:
1. **API Gateway** - In `SecurityConfig.java` with `corsConfigurationSource()` bean
2. **Auth Service** - In `WebConfig.java` with `addCorsMappings()`

When requests went through the API Gateway to the Auth Service, CORS headers were added **twice**, causing the duplicate header error.

## Solution
In a microservices architecture with an API Gateway, **CORS should only be handled at the gateway level**, not in individual backend services.

### Changes Made

#### Auth Service - `/auth-service/src/main/java/com/pm/authservice/config/WebConfig.java`
- **Removed** CORS configuration (`addCorsMappings` method)
- Left the class as a minimal configuration bean with a comment explaining why CORS is not configured

### Why This Works
- All frontend requests go through the API Gateway (port 8080)
- The API Gateway handles CORS once and adds the appropriate headers
- Backend services (like auth-service on port 8084) are not directly accessed by the frontend
- This prevents duplicate CORS headers

### CORS Configuration Location
CORS is now **only** configured in:
- **File**: `/api-gateway/src/main/java/com/pm/apigateway/config/SecurityConfig.java`
- **Method**: `corsConfigurationSource()` bean
- **Configuration**: 
  - Allowed Origins: `http://localhost:3000,http://localhost:5173` (configurable via `cors.allowed-origins`)
  - Allowed Methods: GET, POST, PUT, DELETE, PATCH, OPTIONS
  - Allowed Headers: Authorization, Content-Type, Accept, X-Correlation-ID, X-Request-ID, X-API-Key
  - Credentials: true

## Testing
After rebuilding the auth-service, test:
1. Navigate to `http://localhost:5173/auth?mode=signup`
2. Try to register a new user
3. The CORS error should be resolved

## Rebuild Instructions
```bash
# Rebuild auth-service
cd /home/srikanth-r/Desktop/social-media-backend/auth-service
mvn clean package -DskipTests

# Restart the service (if using Docker)
docker-compose restart auth-service

# Or restart manually if running standalone
```

## Date
December 25, 2025

