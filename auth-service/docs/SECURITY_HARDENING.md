# Security Hardening - Auth Service

## Summary

Removed all authentication bypass mechanisms from the auth-service. The system now enforces that **all authentication must go through the standard login flow**, including demo/development credentials.

## Changes Made

### 1. DevAuthConfig.java - Removed Bypass Fields
**Removed dangerous fields:**
- ❌ `staticToken` - Would allow authentication without login
- ❌ `userId` - Would allow fixed user ID bypasses

**Kept safe fields:**
- ✅ `enabled` - Controls demo user creation
- ✅ `username` - Demo user's username
- ✅ `email` - Demo user's email
- ✅ `password` - Demo user's password (for registration only)

### 2. DevDataInitializer.java - NEW
Created a proper initialization class that:
- Creates a demo user account on startup when `auth.dev.enabled=true`
- Registers the demo user through the normal `AuthService.register()` flow
- Logs the demo credentials for developer convenience
- Does NOT create any authentication bypasses

### 3. application.properties - Added Dev Configuration
```properties
auth.dev.enabled=true
auth.dev.username=demo
auth.dev.email=demo@example.com
auth.dev.password=demo
```

### 4. SECURITY_MODEL.md - NEW
Comprehensive documentation explaining:
- How authentication works (no bypasses)
- What dev mode does (creates demo user) and doesn't do (no bypasses)
- Security guarantees
- Code review checklist

## Security Verification

### ✅ No Static Tokens
- Searched codebase for `staticToken` usage
- Removed from DevAuthConfig
- Not used anywhere in authentication logic

### ✅ No Authentication Bypasses
- JwtAuthenticationFilter only validates JWT tokens (no shortcuts)
- AuthService.login() always validates password
- No conditional logic based on dev mode in authentication flow

### ✅ No Profile-Based Bypasses
- No `@Profile` annotations that change authentication behavior
- No `@ConditionalOn*` that enables bypass code

### ✅ Proper Permission Model
- Only public endpoints use `permitAll()`:
  - `/api/auth/**` (login, register, password reset, email verification)
  - Static assets
  - H2 console (dev only)
- All other endpoints require JWT authentication

## How Dev Mode Works Now

### Old Behavior (INSECURE - Removed)
```java
// This was dangerous and has been removed:
if (devMode && token.equals(staticToken)) {
    return "demo"; // Bypass authentication
}
```

### New Behavior (SECURE)
```java
// On startup, if auth.dev.enabled=true:
authService.register("demo", "demo", "demo@example.com");
// Creates a real user account

// Developers must login normally:
POST /api/auth/login
{"identifier": "demo", "password": "demo"}
// Returns JWT token like any other user
```

## Testing

Developers can now:
1. Start the service with `auth.dev.enabled=true` (default)
2. Demo user is automatically created
3. Login using: `{"identifier": "demo", "password": "demo"}`
4. Receive a valid JWT token
5. Use token for subsequent requests

## Production Safety

For production deployments:
```properties
auth.dev.enabled=false  # No demo user created
```

The removed bypass fields (`staticToken`, `userId`) cannot be re-enabled through configuration since they no longer exist in the code.

## Files Modified

1. `auth-service/src/main/java/com/pm/authservice/service/DevAuthConfig.java`
   - Removed `staticToken` field and getter
   - Removed `userId` field and getter

2. `auth-service/src/main/resources/application.properties`
   - Added `auth.dev.*` configuration properties

## Files Created

1. `auth-service/src/main/java/com/pm/authservice/service/DevDataInitializer.java`
   - Creates demo user on startup (dev mode only)

2. `auth-service/docs/SECURITY_MODEL.md`
   - Complete security documentation

## Verification Steps

Run these commands to verify no bypasses exist:

```bash
# No static token logic
grep -r "staticToken" auth-service/src/main/java/

# No bypass authentication
grep -r "permitAll" auth-service/src/main/java/

# No conditional authentication
grep -r "@Profile" auth-service/src/main/java/
grep -r "ConditionalOn" auth-service/src/main/java/
```

All searches should return no results or only safe configurations.

