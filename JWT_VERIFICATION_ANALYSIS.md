# JWT Token Verification Analysis

**Date:** November 25, 2025  
**Status:** ⚠️ **CRITICAL SECURITY ISSUES FOUND**

## Executive Summary

Your JWT token verification has **serious security gaps**. While the API Gateway validates JWT tokens, most of your microservices (Feed, Media, Messaging) **do not verify JWT tokens at all**. This means:

1. ✅ **API Gateway**: JWT verification working correctly
2. ✅ **Auth Service**: Generates JWT tokens correctly
3. ⚠️ **User Service**: Has JWT infrastructure but is **DISABLED by default** (`app.security.enabled=false`)
4. ❌ **Feed Service**: **NO JWT verification** - completely open
5. ❌ **Media Service**: **NO JWT verification** - completely open
6. ❌ **Messaging Service**: **NO JWT verification** - completely open

---

## Detailed Analysis

### 1. Auth Service (Token Generation) ✅

**Location:** `/auth-service/src/main/java/com/pm/authservice/security/JwtUtil.java`

**Status:** Working correctly

```java
public String generateToken(String username, Long userId) {
    return Jwts.builder()
        .setSubject(username)
        .setIssuedAt(new Date())
        .setExpiration(Date.from(Instant.now().plus(2, ChronoUnit.HOURS)))
        .claim("uid", userId)
        .signWith(key)
        .compact();
}
```

**Secret Key:**
- Property: `auth.jwt.secret`
- Default: `a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ`
- Environment Variable: `AUTH_JWT_SECRET`

**Configuration:** `/auth-service/src/main/resources/application.properties`
```properties
auth.jwt.secret=${AUTH_JWT_SECRET:a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ}
```

---

### 2. API Gateway (Token Validation) ✅

**Location:** `/api-gateway/src/main/java/com/pm/apigateway/security/JwtAuthFilter.java`

**Status:** Working correctly

```java
public JwtAuthFilter(@Value("${security.jwt.secret}") String secret) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
}

@Override
protected void doFilterInternal(...) {
    String token = auth.substring(7);
    Jws<Claims> jws = Jwts.parserBuilder()
        .setSigningKey(key)
        .build()
        .parseClaimsJws(token);
    // ...
}
```

**Secret Key:**
- Property: `security.jwt.secret`
- Default: `a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ`
- Environment Variable: `JWT_SECRET`

**Configuration:** `/api-gateway/src/main/resources/application.yml`
```yaml
security:
  jwt:
    secret: ${JWT_SECRET:a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ}
```

**Protected Routes:**
```java
.requestMatchers("/api/users/**").authenticated()
.requestMatchers("/api/media/**").authenticated()
.requestMatchers("/api/feed/**").authenticated()
```

**✅ GOOD:** API Gateway validates JWT tokens before forwarding requests.

---

### 3. User Service (OAuth2 Resource Server) ⚠️

**Location:** `/user-service/src/main/java/com/pm/userservice/infrastructure/config/SecurityConfig.java`

**Status:** JWT infrastructure present but **DISABLED by default**

```java
@Bean
@ConditionalOnProperty(prefix = "app.security", name = "enabled", havingValue = "true")
SecurityFilterChain jwtFilterChain(HttpSecurity http) throws Exception {
    http.oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
    return http.build();
}

@Bean
@ConditionalOnProperty(prefix = "app.security", name = "enabled", havingValue = "false", matchIfMissing = true)
SecurityFilterChain permitAllFilterChain(HttpSecurity http) throws Exception {
    http.authorizeHttpRequests(registry -> registry.anyRequest().permitAll());
    return http.build();
}
```

**Configuration:** `/user-service/src/main/resources/application.properties`
```properties
# Security: disabled by default; set to true in prod and configure JWT
app.security.enabled=${APP_SECURITY_ENABLED:false}
```

**Dependencies:** Has OAuth2 Resource Server support
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
```

**⚠️ ISSUE:** 
- Security is disabled by default
- When enabled, uses OAuth2 Resource Server (expects issuer URI configuration)
- **Missing JWT secret configuration** for validation
- **No `spring.security.oauth2.resourceserver.jwt.*` properties configured**

---

### 4. Feed Service ❌

**Location:** No security configuration found

**Status:** **NO JWT VERIFICATION**

**Configuration:** `/feed-service/src/main/resources/application.properties`
- No security properties
- No Spring Security dependency in pom.xml
- No JWT validation filters

**❌ CRITICAL:** Feed service is completely open. Anyone can:
- Access feeds
- Manipulate feed data
- No authentication required

---

### 5. Media Service ❌

**Location:** No security configuration found

**Status:** **NO JWT VERIFICATION**

**Configuration:** `/media-service/src/main/resources/application.properties`
- No security properties
- No Spring Security dependency in pom.xml
- No JWT validation filters

**❌ CRITICAL:** Media service is completely open. Anyone can:
- Upload media
- Download media
- Delete media
- No authentication required

---

### 6. Messaging Service ❌

**Location:** No security configuration found

**Status:** **NO JWT VERIFICATION**

**Configuration:** `/messaging-service/src/main/resources/application.properties`
- No security properties
- No Spring Security dependency in pom.xml
- No JWT validation filters

**❌ CRITICAL:** Messaging service is completely open. Anyone can:
- Read messages
- Send messages
- Access conversations
- No authentication required

---

## Security Architecture Issues

### Current Architecture

```
Client Request
    ↓
API Gateway (JWT Validation ✅)
    ↓
Eureka Discovery
    ↓
Backend Services (NO JWT Validation ❌)
    ↓
Database
```

### Problem: Internal Service Bypass

If someone can access your internal network or make direct requests to services:

```
Malicious Request → Feed Service:8083 → Database ❌ (No authentication!)
Malicious Request → Media Service:8082 → Database ❌ (No authentication!)
Malicious Request → Messaging Service:8087 → Database ❌ (No authentication!)
```

### Why This Is Critical

1. **Network Security Assumption**: Your security relies 100% on network isolation
2. **No Defense in Depth**: If API Gateway is bypassed, there's no secondary protection
3. **Service-to-Service Communication**: Services can't securely communicate with each other
4. **Development/Testing**: Local testing might expose services directly
5. **Container Orchestration**: In Kubernetes/Docker, services might be accessible within the cluster

---

## Secret Key Mismatch Issue ⚠️

### Current Secret Key Configuration

| Service | Property | Environment Variable | Default Value |
|---------|----------|---------------------|---------------|
| Auth Service | `auth.jwt.secret` | `AUTH_JWT_SECRET` | `a-very-long-secret...` |
| API Gateway | `security.jwt.secret` | `JWT_SECRET` | `a-very-long-secret...` |

**⚠️ ISSUE:** Two different environment variables!
- Auth Service uses: `AUTH_JWT_SECRET`
- API Gateway uses: `JWT_SECRET`

### Docker Compose Configuration

From `docker-compose.yml`:
```yaml
api-gateway:
  environment:
    - JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ

auth-service:
  environment:
    - AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ
```

**✅ GOOD:** Both have the same value in Docker Compose  
**⚠️ RISKY:** Different variable names could lead to mismatches in other environments

---

## Recommendations

### Priority 1: Critical Security Fixes

#### 1. Add JWT Verification to All Services

Create a shared JWT validation filter for Feed, Media, and Messaging services.

#### 2. Standardize Secret Key Configuration

Use the same environment variable across all services:
- Rename `security.jwt.secret` → `auth.jwt.secret` in API Gateway
- Use `AUTH_JWT_SECRET` everywhere

#### 3. Fix User Service OAuth2 Configuration

Either:
- Option A: Switch to manual JWT validation (like API Gateway)
- Option B: Configure OAuth2 Resource Server properly with issuer URI

### Priority 2: Best Practices

#### 4. Implement Defense in Depth

- All services should validate JWT tokens
- Use mutual TLS for service-to-service communication
- Implement service mesh (Istio, Linkerd) for additional security

#### 5. Secret Management

- Move secrets to environment variables (already done ✅)
- Use secrets management (HashiCorp Vault, AWS Secrets Manager, etc.)
- Rotate secrets regularly
- Use different secrets for dev/staging/prod

#### 6. Network Policies

- Implement network policies to prevent direct service access
- Only allow traffic through API Gateway
- Use firewall rules to restrict internal service ports

---

## Testing Recommendations

### Test 1: Verify API Gateway JWT Validation

```bash
# Should fail (401/403)
curl -X GET http://localhost:8080/api/users/profile

# Should succeed with valid token
curl -X GET http://localhost:8080/api/users/profile \
  -H "Authorization: Bearer <valid-jwt-token>"
```

### Test 2: Test Direct Service Access (Bypass Gateway)

```bash
# These should fail but currently DON'T ❌
curl -X GET http://localhost:8083/feed  # Feed Service
curl -X GET http://localhost:8082/media  # Media Service
curl -X GET http://localhost:8087/api/conversations  # Messaging Service
```

### Test 3: Verify Secret Key Consistency

```bash
# Generate token from auth service
TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"test"}' | jq -r '.token')

# Verify it works through API Gateway
curl -X GET http://localhost:8080/api/users/profile \
  -H "Authorization: Bearer $TOKEN"
```

---

## Implementation Checklist

- [ ] Create shared JWT validation utility class
- [ ] Add Spring Security dependency to Feed Service
- [ ] Add Spring Security dependency to Media Service
- [ ] Add Spring Security dependency to Messaging Service
- [ ] Implement JWT filter for Feed Service
- [ ] Implement JWT filter for Media Service
- [ ] Implement JWT filter for Messaging Service
- [ ] Standardize secret key environment variables
- [ ] Update Docker Compose files
- [ ] Update application.properties files
- [ ] Fix User Service OAuth2 configuration or switch to manual JWT validation
- [ ] Test JWT validation on all services
- [ ] Test direct service access (should fail)
- [ ] Document security configuration
- [ ] Plan secret rotation strategy

---

## Conclusion

**Current Status:** Your JWT tokens are generated and validated correctly at the API Gateway level, but your backend microservices have no JWT verification, creating a critical security vulnerability.

**Risk Level:** 🔴 **HIGH**

**Immediate Action Required:**
1. Add JWT verification to Feed, Media, and Messaging services
2. Test all security configurations
3. Implement network isolation policies
4. Plan for proper secrets management

**Timeline Recommendation:** Fix within 1-2 days before production deployment.

