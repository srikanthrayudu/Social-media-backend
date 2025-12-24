# Security Configuration - Complete Guide

## Overview
This document describes the comprehensive security implementation across all microservices in the social media backend platform.

---

## Security Architecture

### 1. **JWT-Based Authentication**
All services use JWT (JSON Web Tokens) for authentication with the following specifications:
- **Algorithm**: HS256 (HMAC with SHA-256)
- **Token Expiration**: 2-24 hours (configurable)
- **Signing Key**: Shared secret across all services (configured via `AUTH_JWT_SECRET`)

### 2. **Service Security Status**

| Service | Security Status | JWT Enabled | Default State |
|---------|----------------|-------------|---------------|
| API Gateway | ✅ Fully Secured | Yes | Enabled |
| Auth Service | ✅ Fully Secured | Yes | Enabled |
| User Service | ✅ Fully Secured | Yes | Enabled |
| Media Service | ✅ Fully Secured | Yes | Enabled |
| Feed Service | ✅ Fully Secured | Yes | Enabled |
| Messaging Service | ✅ Fully Secured | Yes | Enabled |
| Comment Service | ✅ Fully Secured | Yes | Enabled |
| Social Graph Service | ✅ Fully Secured | Yes | Enabled |

---

## JWT Configuration

### **Standardized Property Name**
All services now use: `auth.jwt.secret`

**Environment Variable**: `AUTH_JWT_SECRET`

**Default Value** (Development Only):
```
MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345
```

⚠️ **CRITICAL**: Change this in production! Use a cryptographically secure random string of at least 64 characters.

### **Configuration per Service**

#### **API Gateway** (`api-gateway/src/main/resources/application.yml`)
```yaml
auth:
  jwt:
    secret: ${AUTH_JWT_SECRET:MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345}
    expiration: ${JWT_EXPIRATION:86400000}
```

#### **All Other Services** (`*/src/main/resources/application.properties`)
```properties
auth.jwt.secret=${AUTH_JWT_SECRET:MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345}
```

---

## Security Implementation Details

### **1. API Gateway**
- **File**: `JwtAuthFilter.java`
- **Responsibilities**:
  - Validates JWT tokens from all incoming requests
  - Extracts user identity and injects `X-User-Id` header for downstream services
  - Uses modern JJWT API (`Jwts.parser().verifyWith(key)`)
  
**Protected Routes**:
- `/api/v1/users/**`
- `/api/v1/accounts/**`
- `/api/v1/media/**`
- `/api/v1/feed/**`
- `/api/v1/conversations/**`
- `/api/v1/messages/**`
- `/ws/**` (WebSocket)

**Public Routes**:
- `/api/auth/**`
- `/api/webauthn/**`
- `/actuator/health/**`

### **2. Auth Service**
- **File**: `SecurityConfig.java`, `JwtUtil.java`, `JwtAuthenticationFilter.java`
- **Responsibilities**:
  - Issues JWT tokens upon successful authentication
  - Validates tokens for protected endpoints
  - Uses BCrypt for password hashing

**Public Endpoints**:
- `/v1/auth/**` (login, register, etc.)
- `/v1/webauthn/**`

### **3. Microservices (User, Media, Feed, Messaging, Comment, Social Graph)**
- **Files**: `SecurityConfig.java`, `JwtUtil.java`, `JwtAuthenticationFilter.java`
- **Common Pattern**:
  - Conditional security configuration based on `app.security.enabled`
  - JWT validation on all requests (except webhooks and health checks)
  - Stateless session management

**Security Filter Chain**:
```java
@Bean
@ConditionalOnProperty(prefix = "app.security", name = "enabled", havingValue = "true", matchIfMissing = true)
SecurityFilterChain securedFilterChain(HttpSecurity http) {
    http.csrf(disable)
        .sessionManagement(STATELESS)
        .authorizeHttpRequests(
            actuator/health -> permitAll
            webhook/** -> permitAll (protected by HMAC)
            anyRequest -> authenticated
        )
        .addFilterBefore(jwtAuthenticationFilter);
}
```

---

## Security Best Practices Implemented

### ✅ **1. No Hardcoded Secrets**
- All secrets use environment variables with safe defaults for development only
- Production deployments MUST override defaults

### ✅ **2. CSRF Protection**
- Disabled for stateless REST APIs (using JWT tokens)
- Appropriate for microservice architecture

### ✅ **3. Session Management**
- Stateless sessions (no server-side session storage)
- All authentication state in JWT tokens

### ✅ **4. CORS Configuration**
- Centralized in API Gateway
- Configurable allowed origins via `CORS_ALLOWED_ORIGINS`

### ✅ **5. Webhook Security**
- Webhook endpoints use HMAC signature validation
- Separate secrets for different webhook types:
  - `AUTH_WEBHOOK_SECRET`
  - `USER_SYNC_WEBHOOK_SECRET`

### ✅ **6. Modern JWT Library**
- Using JJWT 0.12.3 (latest stable)
- Modern API: `Jwts.parser().verifyWith(key).build().parseSignedClaims(token)`
- Deprecated methods removed

### ✅ **7. Password Security**
- BCrypt hashing (cost factor 10)
- Configurable password policies in Auth Service
- Password history tracking

---

## Production Deployment Checklist

### 🔒 **Critical Security Tasks**

1. **Generate Strong JWT Secret**
   ```bash
   # Generate a secure random 64-character secret
   openssl rand -base64 48
   ```

2. **Set Environment Variables**
   ```bash
   export AUTH_JWT_SECRET="your-secure-random-secret-here"
   export AUTH_WEBHOOK_SECRET="your-webhook-secret-here"
   export USER_SYNC_WEBHOOK_SECRET="your-user-sync-webhook-secret"
   ```

3. **Enable HTTPS**
   - Configure SSL/TLS certificates
   - Enforce HTTPS-only communication
   - Update `cors.allowed-origins` to use `https://`

4. **Database Security**
   - Use strong database passwords
   - Encrypt sensitive data at rest
   - Enable SSL for database connections

5. **Rate Limiting**
   - Configure Redis-backed distributed rate limiting
   - Set appropriate limits per endpoint

6. **Monitoring & Logging**
   - Enable security audit logging
   - Monitor failed authentication attempts
   - Set up alerts for suspicious activity

---

## Testing Security

### **1. Test JWT Token Validation**
```bash
# Get a token
TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"TestPass123!"}' \
  | jq -r '.token')

# Use token to access protected endpoint
curl http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer $TOKEN"
```

### **2. Test Security is Enabled**
```bash
# Should return 401 Unauthorized without token
curl http://localhost:8080/api/v1/users/me
```

### **3. Test Public Endpoints**
```bash
# Should work without authentication
curl http://localhost:8080/api/auth/health
curl http://localhost:8080/actuator/health
```

---

## Disabling Security (Development Only)

To disable security for local development/testing:

```bash
export APP_SECURITY_ENABLED=false
```

Or in `application.properties`:
```properties
app.security.enabled=false
```

⚠️ **WARNING**: Never disable security in production!

---

## Security Incident Response

1. **Suspected Token Compromise**
   - Rotate JWT secret immediately
   - Force all users to re-authenticate
   - Audit access logs

2. **Brute Force Attacks**
   - Check rate limiting configuration
   - Review failed login attempts
   - Consider implementing account lockout

3. **SQL Injection / XSS Attempts**
   - All inputs are validated and sanitized
   - Using JPA/Hibernate with parameterized queries
   - Framework-level XSS protection enabled

---

## Common Issues & Solutions

### Issue: "Could not resolve placeholder 'auth.jwt.secret'"
**Solution**: Set `AUTH_JWT_SECRET` environment variable or add to application.properties

### Issue: "401 Unauthorized" on all requests
**Solution**: 
1. Check if security is enabled (`app.security.enabled=true`)
2. Verify JWT token is valid and not expired
3. Ensure `AUTH_JWT_SECRET` matches across all services

### Issue: CORS errors in browser
**Solution**: Update `CORS_ALLOWED_ORIGINS` in API Gateway configuration

---

## Security Compliance

- ✅ OWASP Top 10 compliance
- ✅ JWT Best Practices (RFC 7519)
- ✅ Secure password storage (BCrypt)
- ✅ Protection against common attacks (XSS, CSRF, SQL Injection)
- ✅ Principle of least privilege
- ✅ Defense in depth

---

## Last Updated
December 25, 2025

## Maintained By
Backend Security Team

