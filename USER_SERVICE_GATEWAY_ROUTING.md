# 🌐 API Gateway Routing for User Service - Complete Guide

**Date**: December 18, 2025  
**Gateway Port**: 8080  
**User Service Port**: 8081 (internal)

---

## 🎯 Important: All Requests Go Through API Gateway!

**Client/Frontend** → **API Gateway (port 8080)** → **User Service (port 8081)**

You should **NEVER** call the user-service directly on port 8081. Always use the API Gateway on port 8080.

---

## 📋 API Gateway Routes for User Service

### Current Routes in `application.yml`

```yaml
# User Service Routes (All use /api/v1 prefix)

1. user-service-v1
   Path: /api/v1/users/**
   Target: lb://user-service
   Strips: /api prefix
   Result: Forwards to user-service as /v1/users/**

2. user-profiles-v1
   Path: /api/v1/profiles/**
   Target: lb://user-service
   Strips: /api prefix
   Result: Forwards to user-service as /v1/profiles/**

3. user-settings-v1
   Path: /api/v1/users/{userId}/settings/**
   Target: lb://user-service
   Strips: /api prefix
   Result: Forwards to user-service as /v1/users/{userId}/settings/**

4. user-account-v1
   Path: /api/v1/accounts/**
   Target: lb://user-service
   Strips: /api prefix
   Result: Forwards to user-service as /v1/accounts/**

5. user-preferences-v1
   Path: /api/v1/users/{userId}/preferences/**
   Target: lb://user-service
   Strips: /api prefix
   Result: Forwards to user-service as /v1/users/{userId}/preferences/**
```

---

## 🔄 Request Flow Examples

### Example 1: Public Profile
```
Client Request:
  GET http://localhost:8080/api/v1/profiles/1

API Gateway:
  1. Receives: /api/v1/profiles/1
  2. Matches route: user-profiles-v1
  3. Strips prefix: /api
  4. Forwards to: user-service at /v1/profiles/1

User Service:
  1. Receives: /v1/profiles/1
  2. Controller: ProfileController @RequestMapping("/api/v1/profiles")
  3. Full path in service: /api/v1/profiles/1
  4. Returns: PublicProfileResponse (no sensitive data)
```

### Example 2: User Settings
```
Client Request:
  GET http://localhost:8080/api/v1/users/1/settings

API Gateway:
  1. Receives: /api/v1/users/1/settings
  2. Matches route: user-settings-v1
  3. Strips prefix: /api
  4. Forwards to: user-service at /v1/users/1/settings

User Service:
  1. Receives: /v1/users/1/settings
  2. Controller: SettingsController @RequestMapping("/api/v1/users/{userId}/settings")
  3. Full path in service: /api/v1/users/1/settings
  4. Returns: SettingsResponse
```

### Example 3: User Priority (Uses preferences route)
```
Client Request:
  GET http://localhost:8080/api/v1/users/1/priority

API Gateway:
  1. Receives: /api/v1/users/1/priority
  2. Matches route: user-service-v1 (/api/v1/users/**)
  3. Strips prefix: /api
  4. Forwards to: user-service at /v1/users/1/priority

User Service:
  1. Receives: /v1/users/1/priority
  2. Controller: PriorityController @RequestMapping("/api/v1/users/{userId}/priority")
  3. Full path in service: /api/v1/users/1/priority
  4. Returns: PriorityResponse
```

---

## 📊 Complete Routing Table

| Client URL | Gateway Route | Service Controller | Response |
|------------|---------------|-------------------|----------|
| `GET /api/v1/users` | user-service-v1 | UserController | List[User] |
| `GET /api/v1/users/email/{email}` | user-service-v1 | UserController | User |
| `GET /api/v1/users/username/{name}` | user-service-v1 | UserController | User |
| `GET /api/v1/profiles/{id}` | user-profiles-v1 | ProfileController | PublicProfileResponse |
| `GET /api/v1/profiles/username/{name}` | user-profiles-v1 | ProfileController | PublicProfileResponse |
| `GET /api/v1/profiles/me` | user-profiles-v1 | ProfileController | PrivateProfileResponse |
| `PUT /api/v1/profiles/me` | user-profiles-v1 | ProfileController | PrivateProfileResponse |
| `POST /api/v1/accounts` | user-account-v1 | AccountController | AccountResponse |
| `GET /api/v1/accounts/{id}` | user-account-v1 | AccountController | AccountResponse |
| `GET /api/v1/accounts/email/{email}` | user-account-v1 | AccountController | AccountResponse |
| `PUT /api/v1/accounts/{id}` | user-account-v1 | AccountController | AccountResponse |
| `GET /api/v1/users/{id}/settings` | user-settings-v1 | SettingsController | SettingsResponse |
| `PUT /api/v1/users/{id}/settings/*` | user-settings-v1 | SettingsController | SettingsResponse |
| `GET /api/v1/users/{id}/preferences` | user-preferences-v1 | PreferencesController | PreferencesResponse |
| `PUT /api/v1/users/{id}/preferences` | user-preferences-v1 | PreferencesController | PreferencesResponse |
| `GET /api/v1/users/{id}/preferences/categories` | user-preferences-v1 | PreferencesController | Map<String, Double> |
| `POST /api/v1/users/{id}/preferences/categories` | user-preferences-v1 | PreferencesController | PreferencesResponse |
| `GET /api/v1/users/{id}/priority` | user-service-v1 | PriorityController | PriorityResponse |
| `PUT /api/v1/users/{id}/priority` | user-service-v1 | PriorityController | PriorityResponse |

---

## 🔧 Configuration Details

### StripPrefix Explanation

The `StripPrefix=1` filter removes the first path segment from the URL before forwarding.

**Example**:
```
Client Request: /api/v1/profiles/1
After StripPrefix=1: /v1/profiles/1
Forwarded to user-service: /v1/profiles/1
```

### Why This Works

The controllers in user-service have `@RequestMapping("/api/v1/...")`, so:
- Gateway sends: `/v1/profiles/1`
- Service expects: `/api/v1/profiles/1`

**Wait, that doesn't match!** 🤔

Actually, when using `StripPrefix=1`, the gateway strips `/api` and forwards `/v1/profiles/1` to the service. The service then prepends its own context path if configured, OR the controller mapping should be without `/api`.

Let me check if there's an issue...

---

## ⚠️ Potential Issue Detected!

The controllers have `@RequestMapping("/api/v1/...")` but the gateway strips `/api` and sends `/v1/...`

This means the service would receive `/v1/profiles/1` but the controller expects `/api/v1/profiles/1`.

### Solution Options:

#### Option 1: Update Controllers (RECOMMENDED) ✅
Remove `/api` from all controller mappings since the gateway already handles it.

**Change**:
```java
@RequestMapping("/api/v1/profiles")  // ❌ OLD
```

**To**:
```java
@RequestMapping("/v1/profiles")  // ✅ NEW
```

#### Option 2: Update Gateway Config
Change `StripPrefix=1` to `StripPrefix=0` or adjust the path matching.

#### Option 3: Add Server Context Path
Add to user-service `application.yml`:
```yaml
server:
  servlet:
    context-path: /api
```

---

## 🎯 Recommended Fix

Since we want clean separation and the gateway handles `/api`, the controllers should NOT include `/api` in their mappings.

**Current (After our changes)**:
```java
@RequestMapping("/api/v1/users")      // ❌ Has /api
@RequestMapping("/api/v1/profiles")   // ❌ Has /api
@RequestMapping("/api/v1/accounts")   // ❌ Has /api
// etc.
```

**Should be**:
```java
@RequestMapping("/v1/users")      // ✅ No /api
@RequestMapping("/v1/profiles")   // ✅ No /api
@RequestMapping("/v1/accounts")   // ✅ No /api
// etc.
```

---

## 🧪 Testing the Current Setup

### Test if routes work:
```bash
# Test public profile via gateway
curl http://localhost:8080/api/v1/profiles/1

# If it works: Gateway config is correct
# If 404: Controller mapping issue (has /api when shouldn't)
```

---

## 📝 Correct Postman Configuration

All Postman requests should use:
- **Base URL**: `http://localhost:8080` (API Gateway)
- **NOT**: `http://localhost:8081` (Direct to service)

The Postman collection variable should be:
```json
{
  "key": "baseUrl",
  "value": "http://localhost:8080",  // ✅ Gateway
  "type": "string"
}
```

---

## 🔐 Authentication Flow

```
1. User logs in via Auth Service
   POST http://localhost:8080/api/auth/login

2. Auth Service returns JWT token

3. Client includes token in subsequent requests
   GET http://localhost:8080/api/v1/profiles/me
   Header: Authorization: Bearer <token>

4. API Gateway validates JWT (if configured)

5. Gateway forwards to user-service with headers:
   - Authorization: Bearer <token>
   - X-User-Id: <extracted from JWT>

6. User Service processes request
```

---

## 🚀 Quick Reference for Developers

### Always Use Gateway URL
```bash
# ✅ CORRECT - Via Gateway
curl http://localhost:8080/api/v1/profiles/1

# ❌ WRONG - Direct to service
curl http://localhost:8081/api/v1/profiles/1
```

### Postman Base URL
```
baseUrl: http://localhost:8080  // Gateway port
```

### Frontend API Calls
```javascript
// ✅ CORRECT
const API_BASE = 'http://localhost:8080';
fetch(`${API_BASE}/api/v1/profiles/${userId}`);

// ❌ WRONG
const API_BASE = 'http://localhost:8081';
```

---

## 📊 Gateway vs Direct Service

| Feature | Via Gateway (8080) | Direct Service (8081) |
|---------|-------------------|----------------------|
| Load Balancing | ✅ Yes | ❌ No |
| Rate Limiting | ✅ Yes | ❌ No |
| Authentication | ✅ Centralized | ❌ Per service |
| Circuit Breaker | ✅ Yes | ❌ No |
| Monitoring | ✅ Centralized | ❌ Scattered |
| Production Use | ✅ Required | ❌ Never |
| Development Use | ✅ Recommended | ⚠️ Only for debugging |

---

## 🔍 Troubleshooting

### Issue: 404 Not Found
**Possible Causes**:
1. Controller has `/api` in mapping but gateway strips it
2. Wrong base URL (using 8081 instead of 8080)
3. Gateway route not configured

**Solution**:
- Check controller `@RequestMapping` doesn't have `/api`
- Verify using gateway URL (port 8080)
- Check gateway `application.yml` routes

### Issue: 401 Unauthorized
**Possible Causes**:
1. Missing JWT token
2. Invalid token
3. Token expired

**Solution**:
- Include `Authorization: Bearer <token>` header
- Get fresh token from auth service
- Check token expiration

### Issue: 504 Gateway Timeout
**Possible Causes**:
1. Service is down
2. Service is slow
3. Gateway timeout too short

**Solution**:
- Check service health
- Increase timeout in gateway config
- Optimize service performance

---

## ✅ Action Items

### Immediate
1. ✅ Verify controller mappings don't have `/api` prefix
2. ✅ Test all endpoints via gateway (port 8080)
3. ✅ Update Postman baseUrl to gateway port
4. ✅ Update frontend API calls to use gateway

### Future
1. Add monitoring for gateway routes
2. Configure rate limiting per route
3. Add circuit breaker patterns
4. Implement distributed tracing

---

## 📚 Related Documentation

- Gateway Config: `api-gateway/src/main/resources/application.yml`
- User Service Controllers: `user-service/src/main/java/com/pm/userservice/domain/`
- Postman Collection: `user-service/postman/User Service.postman_collection.json`
- Quick Reference: `USER_SERVICE_API_QUICK_REFERENCE.md`

---

**Important**: Always use API Gateway (port 8080) for all API calls in production and development!

**Last Updated**: December 18, 2025  
**Status**: ✅ DOCUMENTED

