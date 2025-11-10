# Authentication Setup Guide

## Overview

This document explains how authentication works when the **content-generator-testing** service communicates with **media-service** through the **API Gateway**.

---

## 🔐 The Problem

The API Gateway requires authentication for `/media/**` endpoints:

```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/auth/**", "/api/webauthn/**").permitAll()
    .requestMatchers("/feed/**", "/media/**").authenticated()  // ← Requires auth
    .anyRequest().permitAll()
)
```

Without authentication, requests to upload reels would be rejected with **401 Unauthorized**.

---

## ✅ The Solution

We've implemented **two authentication modes**:

### 1. **Testing Mode (API Key)** - Recommended for Development
- Simple API key authentication
- Bypasses JWT complexity
- **Only enabled in development/testing**

### 2. **Production Mode (JWT)** - For Production-like Testing
- Full JWT token authentication
- Matches production security
- Requires valid JWT from auth-service

---

## 🔧 Configuration

### API Gateway Configuration

**File**: `api-gateway/src/main/resources/application.yml`

```yaml
security:
  jwt:
    secret: ${JWT_SECRET:my-super-secret-key-change-this-in-production-min-256-bits-required}
  testing:
    enabled: ${TESTING_MODE:true}  # Enable testing mode
    api-key: ${TESTING_API_KEY:test-api-key-12345}  # API key for testing
```

**Environment Variables** (optional):
- `TESTING_MODE=true` - Enable/disable testing mode
- `TESTING_API_KEY=your-key` - Custom API key
- `JWT_SECRET=your-secret` - JWT signing secret

---

### Content Generator Configuration

**File**: `content-generator-testing/src/main/resources/application.properties`

```properties
# Route through API Gateway
contentgen.use-gateway=true
contentgen.gateway-base-url=http://localhost:8080

# Authentication - API Key (Testing Mode)
contentgen.api-key=test-api-key-12345

# Alternative: JWT Token (Production Mode)
# contentgen.jwt-token=your-jwt-token-here
```

---

## 🚀 How It Works

### Testing Mode Flow

```
Content Generator
    │
    ├─ Adds header: X-API-Key: test-api-key-12345
    │
    ▼
API Gateway
    │
    ├─ TestingApiKeyFilter checks X-API-Key header
    ├─ If valid: Authenticate as "testing-user"
    ├─ If invalid: Continue to JWT filter
    │
    ▼
Media Service
    │
    └─ Processes upload
```

### Production Mode Flow

```
Content Generator
    │
    ├─ Adds header: Authorization: Bearer <jwt-token>
    │
    ▼
API Gateway
    │
    ├─ JwtAuthFilter validates JWT
    ├─ If valid: Extract user from token
    ├─ If invalid: Reject with 401
    │
    ▼
Media Service
    │
    └─ Processes upload
```

### Direct Mode Flow (Bypasses Gateway)

```
Content Generator
    │
    ├─ No authentication headers
    │
    ▼
Media Service (Direct)
    │
    └─ Processes upload (no auth check)
```

---

## 📋 Authentication Modes Comparison

| Mode | Header | When to Use | Security Level |
|------|--------|-------------|----------------|
| **Testing (API Key)** | `X-API-Key: test-api-key-12345` | Development, automated testing | Low (dev only) |
| **Production (JWT)** | `Authorization: Bearer <token>` | Production-like testing, staging | High |
| **Direct (None)** | None | Debugging, isolated testing | None (bypass gateway) |

---

## 🔒 Security Implementation

### TestingApiKeyFilter (New)

**File**: `api-gateway/src/main/java/com/pm/apigateway/security/TestingApiKeyFilter.java`

```java
public class TestingApiKeyFilter extends OncePerRequestFilter {
    private final String validApiKey;

    @Override
    protected void doFilterInternal(HttpServletRequest request, ...) {
        String apiKey = request.getHeader("X-API-Key");
        
        if (apiKey != null && apiKey.equals(validApiKey)) {
            // Authenticate as testing-user
            Authentication auth = new UsernamePasswordAuthenticationToken(
                "testing-user", null, Collections.emptyList()
            );
            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        
        filterChain.doFilter(request, response);
    }
}
```

**Key Points**:
- Checks for `X-API-Key` header
- Only active when `security.testing.enabled=true`
- Runs before JWT filter
- Creates authentication for "testing-user"

---

### SecurityConfig Updates

**File**: `api-gateway/src/main/java/com/pm/apigateway/config/SecurityConfig.java`

```java
@Configuration
public class SecurityConfig {
    @Value("${security.testing.enabled:false}")
    private boolean testingModeEnabled;
    
    @Value("${security.testing.api-key:}")
    private String testingApiKey;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) {
        // ...existing config...
        
        // Add testing API key filter if enabled
        if (testingModeEnabled && testingApiKey != null && !testingApiKey.isEmpty()) {
            http.addFilterBefore(
                new TestingApiKeyFilter(testingApiKey), 
                UsernamePasswordAuthenticationFilter.class
            );
        }
        
        // Add JWT filter (runs after API key filter)
        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}
```

**Filter Chain Order**:
1. TestingApiKeyFilter (if enabled)
2. JwtAuthFilter
3. UsernamePasswordAuthenticationFilter
4. RateLimitFilter

---

### MediaServiceClient Updates

**File**: `content-generator-testing/src/main/java/.../MediaServiceClient.java`

```java
public ReelDto upload(...) {
    // ...existing code...
    
    HttpHeaders headers = new HttpHeaders();
    // ...content type setup...
    
    // Add authentication if going through gateway
    if (props.isUseGateway()) {
        // Prefer API key for testing
        if (props.getApiKey() != null && !props.getApiKey().isBlank()) {
            headers.add("X-API-Key", props.getApiKey());
            log.debug("Using API Key authentication");
        }
        // Fallback to JWT
        else if (props.getJwtToken() != null && !props.getJwtToken().isBlank()) {
            headers.add("Authorization", "Bearer " + props.getJwtToken());
            log.debug("Using JWT token authentication");
        } else {
            log.warn("No authentication configured!");
        }
    }
    
    // ...make request...
}
```

---

## 🧪 Testing

### Test 1: API Key Authentication (Default)

```bash
cd content-generator-testing

# Should work - API key is configured
mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true --contentgen.count=5"
```

**Expected**:
- ✅ Uploads succeed
- ✅ Logs show "Using API Key authentication"
- ✅ No 401 errors

### Test 2: Without Authentication (Should Fail)

```bash
# Remove API key temporarily
mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true --contentgen.api-key= --contentgen.count=1"
```

**Expected**:
- ❌ 401 Unauthorized error
- ❌ Logs show "No authentication configured!"

### Test 3: Direct Mode (No Auth Needed)

```bash
mvnw spring-boot:run -Dspring.profiles.active=direct -Dspring-boot.run.arguments="--contentgen.enabled=true --contentgen.count=5"
```

**Expected**:
- ✅ Uploads succeed (bypasses gateway)
- ✅ No auth headers sent
- ✅ Logs show "Directly calling media-service"

### Test 4: Custom API Key

```bash
# Start gateway with custom API key
cd api-gateway
TESTING_API_KEY=my-custom-key mvnw spring-boot:run

# Use matching key in generator
cd content-generator-testing
mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true --contentgen.api-key=my-custom-key"
```

---

## 🔐 Production Recommendations

### ⚠️ DO NOT Use in Production

Testing mode should **NEVER** be enabled in production:

```yaml
# Production configuration
security:
  testing:
    enabled: false  # ← MUST be false in production
```

### ✅ Production Setup

1. **Disable testing mode** in API Gateway
2. **Use JWT authentication** only
3. **Obtain JWT from auth-service**:
   ```bash
   curl -X POST http://api-gateway:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username":"user","password":"pass"}'
   ```
4. **Use JWT in content-generator**:
   ```properties
   contentgen.jwt-token=eyJhbGciOiJIUzI1NiIs...
   ```

---

## 📊 Configuration Matrix

| Environment | Testing Mode | API Key | JWT | Use Gateway |
|-------------|--------------|---------|-----|-------------|
| **Local Dev** | ✅ Enabled | ✅ Used | ❌ Not needed | ✅ Yes |
| **CI/CD Tests** | ✅ Enabled | ✅ Used | ❌ Not needed | ✅ Yes |
| **Staging** | ⚠️ Optional | ⚠️ Optional | ✅ Preferred | ✅ Yes |
| **Production** | ❌ Disabled | ❌ Never | ✅ Required | ✅ Yes |

---

## 🐛 Troubleshooting

### Problem: 401 Unauthorized

```
Error: 401 Unauthorized
```

**Solutions**:
1. Check API key matches:
   ```bash
   # In api-gateway application.yml
   security.testing.api-key: test-api-key-12345
   
   # In content-generator application.properties
   contentgen.api-key=test-api-key-12345
   ```

2. Verify testing mode is enabled:
   ```yaml
   security.testing.enabled: true
   ```

3. Check logs for authentication:
   ```
   DEBUG : Using API Key authentication
   ```

### Problem: API Key Not Working

**Check**:
1. Gateway is reading the configuration:
   ```bash
   # Check logs on startup
   grep "testing" api-gateway.log
   ```

2. Filter is being added:
   ```java
   // Should see in SecurityConfig
   if (testingModeEnabled && testingApiKey != null)
   ```

3. Header is being sent:
   ```bash
   # Enable RestTemplate debug logging
   logging.level.org.springframework.web.client.RestTemplate=DEBUG
   ```

### Problem: Still Getting 401 with API Key

**Workaround**: Use direct mode (bypass gateway):
```properties
contentgen.use-gateway=false
contentgen.base-url=http://localhost:8082
```

---

## 📝 Summary

### What Was Added

1. ✅ **TestingApiKeyFilter** - Simple API key authentication
2. ✅ **Testing mode configuration** - Enable/disable in API Gateway
3. ✅ **API key support** - content-generator sends X-API-Key header
4. ✅ **JWT support** - Alternative for production-like testing
5. ✅ **Auto-selection** - Prefers API key, falls back to JWT
6. ✅ **Logging** - Clear indication of auth method used

### Default Behavior

**When using gateway** (`contentgen.use-gateway=true`):
- ✅ Automatically sends API key header
- ✅ API Gateway authenticates using TestingApiKeyFilter
- ✅ Request proceeds to media-service

**When bypassing gateway** (`contentgen.use-gateway=false`):
- ✅ No authentication needed
- ✅ Direct connection to media-service
- ✅ Useful for debugging

### Security Notes

- 🔒 Testing mode is **only for development**
- 🔒 Change default API key in production environments
- 🔒 Use environment variables for sensitive values
- 🔒 JWT is the recommended production authentication

---

**Status**: ✅ COMPLETE  
**Last Updated**: November 8, 2025  
**Version**: 1.0  
**Security Level**: Development/Testing

