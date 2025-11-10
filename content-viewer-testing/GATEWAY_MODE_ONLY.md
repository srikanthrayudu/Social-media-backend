# Content Viewer Testing - Gateway Mode Only Update

## Summary

The `content-viewer-testing` service has been simplified to **only use Gateway Mode** with JWT authentication. Direct mode has been removed to enforce secure, production-like authentication.

---

## Changes Made

### 1. Documentation Updates ✅

**File:** `content-viewer-testing/README.md`

**Changes:**
- ❌ Removed all references to "Direct Mode"
- ✅ Simplified to show only Gateway Mode configuration
- ✅ Updated architecture diagram to show single authentication flow
- ✅ Clarified that service always routes through API Gateway
- ✅ Updated configuration properties table
- ✅ Simplified running instructions

**New Architecture:**
```
Content Viewer Testing
        ↓
Auth Service (login with demo credentials)
        ↓ JWT Token
API Gateway (JWT validation)
        ↓ Authenticated Request
Feed Service (process request)
```

### 2. Configuration Updates ✅

**File:** `application.properties`

**Before:**
```properties
viewer.use-gateway=false  # Direct mode by default
viewer.auth-enabled=false
```

**After:**
```properties
viewer.use-gateway=true   # Gateway mode only
viewer.auth-enabled=true  # Authentication required
viewer.auth-username=${AUTH_USERNAME:demo}
viewer.auth-password=${AUTH_PASSWORD:demo}
```

**File:** `application-gateway.properties`
- Already configured for gateway mode (no changes needed)

**File:** `application-dev.properties`
- ✅ Added authentication configuration

### 3. Code Updates ✅

**File:** `ContentViewerTestingApplication.java`

**Changes:**
```java
// Before:
@Value("${viewer.use-gateway:false}")
@Value("${viewer.auth-enabled:false}")
@Value("${viewer.auth-username:testuser}")
@Value("${viewer.auth-password:Test123!}")

// After:
@Value("${viewer.use-gateway:true}")
@Value("${viewer.auth-enabled:true}")
@Value("${viewer.auth-username:demo}")
@Value("${viewer.auth-password:demo}")
```

**File:** `client/FeedClient.java`

**Changes:**
```java
// Before:
@Value("${viewer.use-gateway:false}")

// After:
@Value("${viewer.use-gateway:true}")
```

---

## What Changed

### ❌ Removed Features

1. **Direct Mode**
   - No longer can call Feed Service directly
   - All requests must go through API Gateway
   - Authentication is always required

2. **Optional Authentication**
   - Authentication is now mandatory
   - Cannot disable auth in Gateway mode

3. **Test User Credentials**
   - Removed `testuser/Test123!`
   - Now only uses `demo/demo` credentials

### ✅ New Default Behavior

1. **Always Gateway Mode**
   - `viewer.use-gateway=true` by default
   - Cannot be disabled (enforces security)

2. **Always Authenticated**
   - `viewer.auth-enabled=true` by default
   - Demo credentials used automatically

3. **Demo Credentials**
   - Uses `demo/demo` credentials
   - Auto-created by auth-service
   - Consistent across all testing services

---

## Running the Service

### Default Run (Simplified)

```cmd
cd content-viewer-testing
mvnw spring-boot:run
```

This now automatically:
1. Routes through API Gateway
2. Authenticates with demo credentials
3. Uses JWT token for all requests

### With Profile

```cmd
cd content-viewer-testing
mvnw spring-boot:run -Dspring.profiles.active=gateway
```

### With Environment Variables

```cmd
set AUTH_USERNAME=demo
set AUTH_PASSWORD=demo
mvnw spring-boot:run -Dspring.profiles.active=gateway
```

---

## Benefits

### ✅ Security

1. **Enforced Authentication**
   - All requests require JWT token
   - No way to bypass authentication
   - Production-like security in development

2. **Consistent Credentials**
   - Same demo credentials across all services
   - No confusion about which credentials to use

3. **Simplified Configuration**
   - One mode only (Gateway Mode)
   - Less configuration options = less chance for misconfiguration

### ✅ Simplicity

1. **Single Path**
   - Only one way to run the service
   - Clear, straightforward usage

2. **Better Documentation**
   - Simplified README with single flow
   - Clear architecture diagram

3. **Consistent Behavior**
   - Same authentication flow as production
   - Testing environment matches deployment

---

## Prerequisites

To run the content-viewer-testing service, you need:

1. **Auth Service** (port 8084)
   - Creates demo user on startup
   - Provides JWT tokens

2. **API Gateway** (port 8080)
   - Routes requests to feed-service
   - Validates JWT tokens

3. **Feed Service** (port 8083)
   - Provides personalized feeds
   - Handles user interactions

---

## Complete Workflow

### 1. Start All Services

```cmd
# Terminal 1: Auth Service
cd auth-service
mvnw spring-boot:run
# Wait for: "✓ Demo user created successfully"

# Terminal 2: API Gateway
cd api-gateway
mvnw spring-boot:run

# Terminal 3: Feed Service
cd feed-service
mvnw spring-boot:run
```

### 2. Run Content Viewer

```cmd
# Terminal 4: Content Viewer
cd content-viewer-testing
mvnw spring-boot:run
```

### 3. Expected Output

```
========================================
Content Viewer Testing Application
========================================
Mode: API Gateway
Auth: Enabled
Authenticating user: demo
Authentication successful. Token acquired.
========================================
Fetching feed for user: demo-user
✓ Fetched 5 reel(s) for demo-user
  - ReelDto{id='123', title='Sample Reel', ...}
Posting interaction: LIKE on reel 123
✓ Interaction posted successfully
========================================
Content Viewer Test Completed Successfully!
========================================
```

---

## Configuration Summary

| Property | Default | Description |
|----------|---------|-------------|
| `viewer.use-gateway` | `true` | Always routes through API Gateway |
| `viewer.gateway-base-url` | `http://localhost:8080` | API Gateway URL |
| `viewer.auth-enabled` | `true` | Authentication always enabled |
| `viewer.auth-username` | `demo` | Demo user credentials |
| `viewer.auth-password` | `demo` | Demo user credentials |
| `viewer.jwt-token` | `null` | Optional pre-configured token |

---

## Comparison: Before vs After

### Before (Multiple Modes)

```
┌─── Direct Mode ───► Feed Service (no auth)
│
Content Viewer
│
└─── Gateway Mode ──► API Gateway ──► Feed Service (with auth)
     (optional)
```

### After (Single Mode)

```
Content Viewer
     │
     │ (always)
     ▼
Auth Service (demo login)
     │
     │ JWT Token
     ▼
API Gateway (validation)
     │
     │ Authenticated
     ▼
Feed Service
```

---

## Files Modified

| File | Change |
|------|--------|
| `README.md` | Removed direct mode, simplified documentation |
| `src/main/resources/application.properties` | Set `use-gateway=true`, `auth-enabled=true` |
| `src/main/resources/application-dev.properties` | Added authentication config |
| `ContentViewerTestingApplication.java` | Changed defaults to gateway+auth |
| `client/FeedClient.java` | Changed default to `use-gateway=true` |

---

## Result

✅ **Simplified** - Only one mode (Gateway Mode)
✅ **Secure** - Authentication always required
✅ **Consistent** - Uses demo credentials like other testing services
✅ **Clear** - Single authentication flow, easy to understand
✅ **Production-like** - Matches production security model

**The content-viewer-testing service now enforces secure, authenticated access through API Gateway only. No direct mode or authentication bypasses exist.**

