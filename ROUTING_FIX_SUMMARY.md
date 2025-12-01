# API Gateway Routing Fix

## Problem Identified

The API Gateway had an incorrect `StripPrefix` configuration for user-service endpoints, causing routing failures.

### Original Configuration Issue

**API Gateway Route:**
```yaml
- id: user-service
  uri: lb://user-service
  predicates:
    - Path=/api/users/**
  filters:
    - StripPrefix=2  # ❌ INCORRECT - strips /api/users
```

**User Service Controller:**
```java
@RestController
@RequestMapping("/users")  # Expects /users/** path
```

### What Was Happening

When a request came to `/api/users/123`:
1. StripPrefix=2 removed TWO path segments: `/api` and `/users`
2. Only `/123` reached the user-service
3. But the controller expected `/users/123`
4. Result: **404 Not Found** errors

## Solution Applied

### 1. Fixed User Service Route

Changed `StripPrefix=2` to `StripPrefix=1`:

```yaml
- id: user-service
  uri: lb://user-service
  predicates:
    - Path=/api/users/**
  filters:
    - StripPrefix=1  # ✅ CORRECT - only strips /api
```

Now `/api/users/123` → `/users/123` ✅

### 2. Added Missing Routes

Added routes for other user-service endpoints:

```yaml
- id: user-profiles
  uri: lb://user-service
  predicates:
    - Path=/api/profiles/**
  filters:
    - StripPrefix=1

- id: user-settings
  uri: lb://user-service
  predicates:
    - Path=/api/settings/**
  filters:
    - StripPrefix=1

- id: user-account
  uri: lb://user-service
  predicates:
    - Path=/api/account/**
  filters:
    - StripPrefix=1

- id: user-preferences
  uri: lb://user-service
  predicates:
    - Path=/api/preferences/**
  filters:
    - StripPrefix=1
```

## How to Apply the Fix

### If using Docker Compose:

```bash
# Rebuild and restart the API gateway
docker-compose up -d --build api-gateway

# Or restart all services
docker-compose down
docker-compose up -d
```

### If running services directly:

```bash
# Rebuild API Gateway
cd api-gateway
./mvnw clean package -DskipTests

# Restart the service
java -jar target/api-gateway-*.jar
```

## Testing the Fix

Test user-service endpoints through the API gateway:

```bash
# Get all users
curl http://localhost:8080/api/users

# Get user by ID
curl http://localhost:8080/api/users/1

# Get profile
curl http://localhost:8080/api/profiles/1

# Get profile by username
curl http://localhost:8080/api/profiles/username/testuser
```

## Other Services Routing (for reference)

All routes are now consistent with `StripPrefix=1`:

- `/api/auth/**` → auth-service (no strip prefix needed)
- `/api/users/**` → user-service `/users/**` ✅
- `/api/profiles/**` → user-service `/profiles/**` ✅
- `/api/media/**` → media-service `/media/**`
- `/api/conversations/**` → messaging-service `/conversations/**`
- `/api/messages/**` → messaging-service `/messages/**`

**Exception:** feed-service uses `StripPrefix=2` (needs verification if this is correct)

## Date Fixed
December 18, 2025

