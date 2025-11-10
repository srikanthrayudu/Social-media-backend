# Testing Services Authentication - Demo Credentials

## Overview

The testing services (`content-generator-testing` and `content-viewer-testing`) are configured to use **demo credentials** that are automatically created by the auth-service. This ensures:

✅ **Secure authentication** - No hardcoded bypasses
✅ **Consistent credentials** - All testing services use the same demo user
✅ **Easy development** - Demo user is auto-created on startup
✅ **Production-like flow** - Services authenticate through standard login

---

## Demo Credentials

### Default Credentials
- **Username:** `demo`
- **Password:** `demo`
- **Email:** `demo@example.com`

### How Demo User is Created

The demo user is automatically created by `auth-service` when it starts:

1. Auth-service starts with `auth.dev.enabled=true` (default)
2. `DevDataInitializer` runs and calls `AuthService.register()`
3. Demo user is created with bcrypt-hashed password
4. Demo user exists as a real database record

**Important:** This is NOT a bypass mechanism. The demo user is a regular user that must authenticate through the standard login flow.

---

## Service Configuration

### Content Generator Testing

**File:** `content-generator-testing/src/main/resources/application.properties`

```properties
# Authentication with auth-service (enabled by default)
contentgen.authenticate-first=true
contentgen.auth-service-url=http://localhost:8084
contentgen.auth-username=${AUTH_USERNAME:demo}
contentgen.auth-password=${AUTH_PASSWORD:demo}
```

**Authentication Flow:**
```
1. Content generator starts
   ↓
2. Authenticates: POST /api/auth/login with demo credentials
   ↓
3. Receives JWT token
   ↓
4. Uses JWT token for all uploads via API Gateway
```

### Content Viewer Testing

**File:** `content-viewer-testing/src/main/resources/application.properties`

```properties
# Authentication settings (enabled when using API Gateway)
viewer.auth-enabled=false  # Enable when viewer.use-gateway=true
viewer.auth-base-url=http://localhost:8080
viewer.auth-login-path=/api/auth/login
viewer.auth-username=${AUTH_USERNAME:demo}
viewer.auth-password=${AUTH_PASSWORD:demo}
```

**Authentication Flow:**
```
1. Content viewer starts with gateway mode
   ↓
2. Authenticates: POST /api/auth/login with demo credentials
   ↓
3. Receives JWT token
   ↓
4. Uses JWT token for all feed requests via API Gateway
```

---

## Running Testing Services

### Prerequisites

1. **Start Auth Service** (creates demo user automatically)
   ```cmd
   cd auth-service
   mvnw spring-boot:run
   ```
   Look for log message: `✓ Demo user created successfully: Username: demo, Password: demo`

2. **Start API Gateway** (validates JWT tokens)
   ```cmd
   cd api-gateway
   mvnw spring-boot:run
   ```

3. **Start Backend Services** (media-service, feed-service, etc.)
   ```cmd
   cd media-service
   mvnw spring-boot:run
   
   cd feed-service
   mvnw spring-boot:run
   ```

### Running Content Generator

```cmd
cd content-generator-testing
mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true"
```

**Expected Output:**
```
Authenticating with auth-service...
Logging in with credentials: username=demo
✅ Authentication successful! JWT token obtained.
Uploading content through API Gateway...
```

### Running Content Viewer

**Gateway Mode (with authentication):**
```cmd
cd content-viewer-testing
mvnw spring-boot:run -Dspring.profiles.active=gateway
```

**Expected Output:**
```
========================================
Content Viewer Testing Application
========================================
Mode: API Gateway

[INFO] Authenticating with auth-service...
[INFO] Successfully authenticated user: demo
[INFO] Fetching feed via API Gateway...
```

---

## Environment Variable Override

You can override the demo credentials using environment variables:

### Windows (CMD)
```cmd
set AUTH_USERNAME=myuser
set AUTH_PASSWORD=mypass
mvnw spring-boot:run
```

### Windows (PowerShell)
```powershell
$env:AUTH_USERNAME="myuser"
$env:AUTH_PASSWORD="mypass"
mvnw spring-boot:run
```

### Linux/Mac
```bash
export AUTH_USERNAME=myuser
export AUTH_PASSWORD=mypass
mvnw spring-boot:run
```

---

## Security Notes

### ✅ Secure Implementation

1. **No Bypasses**
   - Demo credentials authenticate through standard login endpoint
   - No static tokens or backdoors
   - JWT tokens are validated on every request

2. **Real Authentication**
   - Password is bcrypt-hashed in database
   - JWT tokens have 2-hour expiration
   - Tokens are cryptographically signed

3. **Production-Like**
   - Same authentication flow as production
   - Same security validation
   - Only difference: demo user is auto-created

### ⚠️ Development Only

The demo user is intended for **development and testing only**:

```properties
# In production, disable demo user creation
auth.dev.enabled=false
```

When disabled:
- No demo user is created
- Testing services must be configured with real user credentials
- Or use different testing strategies

---

## Troubleshooting

### Issue: "Authentication failed"

**Cause:** Auth-service might not be running or demo user not created

**Solution:**
1. Verify auth-service is running on port 8084
2. Check auth-service logs for: `✓ Demo user created successfully`
3. Ensure `auth.dev.enabled=true` in auth-service

### Issue: "401 Unauthorized" when uploading

**Cause:** JWT token not being sent or is invalid

**Solution:**
1. Verify `contentgen.authenticate-first=true`
2. Check that authentication succeeded (look for `✅ Authentication successful!`)
3. Ensure API Gateway is running and configured correctly

### Issue: "Connection refused to localhost:8084"

**Cause:** Auth-service not running

**Solution:**
```cmd
cd auth-service
mvnw spring-boot:run
```

---

## Configuration Summary

| Service | Property | Default | Purpose |
|---------|----------|---------|---------|
| **auth-service** | `auth.dev.enabled` | `true` | Auto-create demo user |
| **auth-service** | `auth.dev.username` | `demo` | Demo username |
| **auth-service** | `auth.dev.password` | `demo` | Demo password |
| **content-generator** | `contentgen.authenticate-first` | `true` | Enable authentication |
| **content-generator** | `contentgen.auth-username` | `demo` | Login username |
| **content-generator** | `contentgen.auth-password` | `demo` | Login password |
| **content-viewer** | `viewer.auth-enabled` | `false` | Enable auto-login |
| **content-viewer** | `viewer.auth-username` | `demo` | Login username |
| **content-viewer** | `viewer.auth-password` | `demo` | Login password |

---

## Complete Testing Workflow

```mermaid
graph TD
    A[Start Auth Service] -->|Creates demo user| B[Demo User in DB]
    B --> C[Start API Gateway]
    C --> D[Start Backend Services]
    D --> E[Run Testing Services]
    E -->|Login with demo credentials| F[Get JWT Token]
    F -->|Use token| G[Access Protected Endpoints]
    G --> H[Testing Complete]
```

### Step-by-Step

1. **Start all services**
   ```cmd
   cd auth-service && start mvnw spring-boot:run
   cd api-gateway && start mvnw spring-boot:run
   cd media-service && start mvnw spring-boot:run
   cd feed-service && start mvnw spring-boot:run
   ```

2. **Verify demo user created**
   - Check auth-service logs for: `✓ Demo user created successfully`

3. **Run content generator**
   ```cmd
   cd content-generator-testing
   mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true"
   ```

4. **Run content viewer**
   ```cmd
   cd content-viewer-testing
   mvnw spring-boot:run -Dspring.profiles.active=gateway
   ```

5. **Verify authentication**
   - Content generator logs: `✅ Authentication successful!`
   - Content viewer logs: `Successfully authenticated user: demo`

---

## Related Documentation

- `auth-service/docs/SECURITY_MODEL.md` - Complete security documentation
- `auth-service/docs/DEV_QUICK_START.md` - Auth service usage guide
- `content-generator-testing/README.md` - Content generator usage
- `content-generator-testing/AUTH_SERVICE_INTEGRATION.md` - Auth integration details
- `content-viewer-testing/README.md` - Content viewer usage

---

**Summary:** All testing services use secure, production-like authentication with demo credentials. No bypasses exist - authentication always goes through the standard login flow.

