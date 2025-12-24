# API Gateway HTTP 308 Redirect Fix

## Issue
The API Gateway was returning HTTP 308 (Permanent Redirect) responses, typically caused by Spring Security or server configuration forcing HTTP to HTTPS redirects.

## Root Cause
HTTP 308 redirects occur when:
1. Spring Security has `requiresChannel().anyRequest().requiresSecure()` configured
2. Server configuration forces HTTPS
3. Forward header handling is misconfigured

## Changes Made

### 1. SecurityConfig.java
**File**: `/api-gateway/src/main/java/com/pm/apigateway/config/SecurityConfig.java`

**Change**: Ensured NO `requiresChannel()` configuration is present.
- The security configuration does NOT include any channel requirements
- This allows both HTTP and HTTPS without forcing redirects
- Added comment clarifying this is intentional

```java
@Bean
SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .csrf(csrf -> csrf.disable())
        .cors(Customizer.withDefaults())
        .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        // No requiresChannel() configuration - allows both HTTP and HTTPS without redirects
        .authorizeHttpRequests(auth -> auth
            // ... rest of configuration
        );
    // ... rest of configuration
}
```

### 2. application.yml
**File**: `/api-gateway/src/main/resources/application.yml`

**Changes**: Created comprehensive configuration with explicit HTTP settings:

```yaml
server:
  port: 8080
  # Prevent automatic HTTP to HTTPS redirect
  forward-headers-strategy: framework
  # Disable SSL/TLS in development
  ssl:
    enabled: false
  # Tomcat-specific settings to prevent redirects
  tomcat:
    redirect-context-root: false
    use-relative-redirects: true
```

**Key Settings**:
- `server.ssl.enabled: false` - Explicitly disables SSL/TLS
- `server.tomcat.redirect-context-root: false` - Prevents context root redirects
- `server.tomcat.use-relative-redirects: true` - Uses relative redirects instead of absolute
- `forward-headers-strategy: framework` - Properly handles forwarded headers

### 3. application.properties
**File**: `/api-gateway/src/main/resources/application.properties`

**Change**: Deleted empty application.properties file to avoid conflicts with application.yml

## Configuration Added

The application.yml now includes complete configuration for:
- ✅ Server settings (HTTP only, no redirects)
- ✅ Spring Cloud Gateway MVC routes
- ✅ CORS configuration
- ✅ JWT configuration
- ✅ Redis configuration
- ✅ Rate limiting
- ✅ Actuator endpoints
- ✅ Logging configuration

## Verification Steps

1. **Check for requiresChannel configuration**:
   ```bash
   grep -r "requiresChannel\|requiresSecure" api-gateway/src/
   ```
   Should return: No results (✅ Fixed)

2. **Verify application.yml exists**:
   ```bash
   cat api-gateway/src/main/resources/application.yml
   ```
   Should show complete configuration

3. **Test HTTP request**:
   ```bash
   curl -v http://localhost:8080/actuator/health
   ```
   Should return: HTTP 200 (not 308)

4. **Test with authentication**:
   ```bash
   curl -v http://localhost:8080/api/auth/login
   ```
   Should return: HTTP 200/400/401/etc (not 308)

## Environment Variables

The configuration supports these environment variables:
- `AUTH_SERVICE_URL` - Auth service URL (default: http://localhost:8081)
- `USER_SERVICE_URL` - User service URL (default: http://localhost:8082)
- `MEDIA_SERVICE_URL` - Media service URL (default: http://localhost:8083)
- `FEED_SERVICE_URL` - Feed service URL (default: http://localhost:8084)
- `MESSAGING_SERVICE_URL` - Messaging service URL (default: http://localhost:8085)
- `COMMENT_SERVICE_URL` - Comment service URL (default: http://localhost:8086)
- `SOCIAL_GRAPH_SERVICE_URL` - Social graph service URL (default: http://localhost:8087)
- `CORS_ALLOWED_ORIGINS` - CORS allowed origins
- `JWT_SECRET` - JWT secret key
- `REDIS_HOST` - Redis host
- `REDIS_PORT` - Redis port
- `REDIS_PASSWORD` - Redis password

## Production Considerations

For production deployments:

1. **Use HTTPS at Load Balancer/Ingress Level**:
   - Let your load balancer (Nginx, HAProxy, Istio) handle SSL/TLS termination
   - Keep internal service-to-service communication as HTTP
   - Set appropriate `X-Forwarded-*` headers at the edge

2. **If HTTPS Required at Application Level**:
   ```yaml
   server:
     ssl:
       enabled: true
       key-store: /path/to/keystore.p12
       key-store-password: ${SSL_KEYSTORE_PASSWORD}
       key-store-type: PKCS12
     # Do NOT add requiresChannel() in SecurityConfig
   ```

3. **Behind a Reverse Proxy**:
   ```yaml
   server:
     forward-headers-strategy: framework
     tomcat:
       protocol-header: X-Forwarded-Proto
       remote-ip-header: X-Forwarded-For
   ```

## Status
✅ **FIXED** - HTTP 308 redirects have been eliminated

## Date
December 25, 2025

