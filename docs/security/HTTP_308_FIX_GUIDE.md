# HTTP 308 Permanent Redirect - Troubleshooting Guide

## What is HTTP 308?

HTTP 308 Permanent Redirect indicates that the requested resource has been permanently moved to a different URL, usually from HTTP to HTTPS.

## Common Causes

### 1. Spring Security HTTPS Redirect
The most common cause - Spring Security configured to require HTTPS for all requests.

### 2. Reverse Proxy/Load Balancer
nginx, Apache, or cloud load balancer forcing HTTPS.

### 3. Application Configuration
Explicit redirect configuration in application properties.

### 4. Framework Defaults
Some Spring Boot versions/starters default to HTTPS in certain profiles.

## Quick Diagnosis

### Run the Troubleshooting Script
```bash
./troubleshoot-308.sh
```

This script will:
- ✅ Check if services are running
- ✅ Test HTTP connectivity
- ✅ Identify the source of 308 redirect
- ✅ Suggest specific fixes

### Manual Test
```bash
# Test API Gateway
curl -I http://localhost:8080/actuator/health

# Expected for HTTP 308:
# HTTP/1.1 308 Permanent Redirect
# Location: https://localhost:8080/actuator/health

# Expected for normal:
# HTTP/1.1 200 OK
```

## Solutions

### Solution 1: Disable HTTPS Redirect in Security Config (Recommended for Local Development)

#### For API Gateway

**File:** `api-gateway/src/main/java/.../config/SecurityConfig.java`

Find and comment out or remove:
```java
// REMOVE OR COMMENT THIS:
.requiresChannel()
    .anyRequest().requiresSecure()

// OR THIS:
.requiresChannel(channel -> channel
    .anyRequest().requiresSecure()
)
```

#### For Auth Service

**File:** `auth-service/src/main/java/.../config/SecurityConfig.java`

Same as above - remove `requiresChannel().anyRequest().requiresSecure()`

### Solution 2: Use Profile-Specific Configuration

Add to `application.properties` or `application.yml`:

```properties
# For local profile - disable HTTPS redirect
spring.profiles.active=local
security.require-ssl=false
server.ssl.enabled=false
```

### Solution 3: Accept HTTPS for Local Development

If you want to keep HTTPS:

1. **Generate self-signed certificate:**
```bash
keytool -genkeypair -alias tomcat -keyalg RSA -keysize 2048 \
  -storetype PKCS12 -keystore keystore.p12 -validity 3650 \
  -storepass password
```

2. **Configure application.properties:**
```properties
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=password
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=tomcat
server.port=8443
```

3. **Access via HTTPS:**
```bash
curl -k https://localhost:8443/actuator/health
```

### Solution 4: Environment-Specific Security

Create separate SecurityConfig for different environments:

```java
@Configuration
@Profile("local")
public class LocalSecurityConfig {
    // No HTTPS requirement
}

@Configuration
@Profile("prod")
public class ProdSecurityConfig {
    // Require HTTPS
    .requiresChannel().anyRequest().requiresSecure()
}
```

## Specific Fixes for This Project

### Check Current Configuration

```bash
# Search for HTTPS redirect configuration
grep -r "requiresChannel\|requiresSecure" api-gateway/src/
grep -r "requiresChannel\|requiresSecure" auth-service/src/
grep -r "requiresChannel\|requiresSecure" user-service/src/

# Check application properties
grep -i "ssl\|https\|secure" */src/main/resources/application*
```

### Apply Fix

If you find `requiresSecure()` configuration:

1. **Stop services:**
```bash
./run-local-complete.sh stop-services
```

2. **Edit SecurityConfig.java** in the affected service

3. **Comment out HTTPS redirect:**
```java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        // ... other configuration ...
        
        // COMMENT THIS OUT FOR LOCAL DEVELOPMENT:
        // .requiresChannel()
        //     .anyRequest().requiresSecure()
        
        // ... rest of configuration ...
}
```

4. **Rebuild and restart:**
```bash
mvn clean install -DskipTests
./run-local-complete.sh services
```

## Verification

### Test After Fix

```bash
# Should return HTTP 200
curl -I http://localhost:8080/actuator/health

# Should show health status
curl http://localhost:8080/actuator/health

# Test auth endpoint
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "Test@123456"
  }'
```

### Expected Results

✅ HTTP 200 OK (not 308)
✅ JSON response with data
✅ No redirect to HTTPS

## Prevention

### For Local Development

Add to `.gitignore` already-ignored `application-local.properties`:
```properties
# application-local.properties (not committed)
security.require-ssl=false
server.ssl.enabled=false
```

### For Production

Keep HTTPS enabled and use proper certificates:
```properties
# application-prod.properties
security.require-ssl=true
server.ssl.enabled=true
server.ssl.key-store=/path/to/cert.p12
server.ssl.key-store-password=${SSL_PASSWORD}
```

## Troubleshooting

### Still Getting 308?

1. **Clear browser cache** - browsers cache 308 redirects aggressively
```bash
# Use curl instead of browser for testing
curl -I http://localhost:8080/actuator/health
```

2. **Check all services** - one service might be redirecting
```bash
for port in 8080 8081 8082 8083 8084 8085 8086 8087; do
    echo "Port $port:"
    curl -I http://localhost:$port/actuator/health 2>&1 | head -3
    echo ""
done
```

3. **Check logs for SSL/TLS errors**
```bash
tail -f logs/local/*.log | grep -i "ssl\|tls\|https\|308"
```

4. **Verify no proxy** - ensure no system proxy forcing HTTPS
```bash
echo $HTTP_PROXY
echo $HTTPS_PROXY
unset HTTP_PROXY HTTPS_PROXY  # if set
```

### Services Not Starting?

If HTTP 308 appears immediately without services being fully started:

1. **Wait for services to fully start:**
```bash
tail -f logs/local/api-gateway.log
# Wait for "Started ApiGatewayApplication"
```

2. **Check service health:**
```bash
./run-local-complete.sh status
```

3. **Restart if needed:**
```bash
./run-local-complete.sh restart
```

## Production Considerations

### Why HTTPS is Important in Production

- ✅ Encrypts data in transit
- ✅ Protects JWT tokens
- ✅ Prevents man-in-the-middle attacks
- ✅ Required for modern browsers
- ✅ SEO benefits

### Recommended Production Setup

1. **Use Let's Encrypt** for free SSL certificates
2. **Terminate SSL at load balancer** (AWS ALB, nginx)
3. **Use HTTP between load balancer and services** (internal network)
4. **Or use mTLS** for service-to-service communication

## Quick Reference

### Disable HTTPS Redirect (Local Dev)
```java
// Comment out in SecurityConfig:
// .requiresChannel().anyRequest().requiresSecure()
```

### Enable HTTPS with Self-Signed Cert
```bash
keytool -genkeypair -alias tomcat -keyalg RSA -keystore keystore.p12
# Add to application.properties: server.ssl.enabled=true
```

### Test for 308
```bash
curl -I http://localhost:8080/actuator/health | grep HTTP
```

### Fix and Restart
```bash
# 1. Edit SecurityConfig
# 2. Rebuild
mvn clean install -DskipTests
# 3. Restart
./run-local-complete.sh stop-services
./run-local-complete.sh services
```

## Summary

HTTP 308 is almost always caused by:
1. **Spring Security HTTPS redirect** (most common)
2. **Proxy/load balancer configuration**
3. **Application properties forcing SSL**

**For local development:** Disable HTTPS redirect in SecurityConfig
**For production:** Keep HTTPS enabled with proper certificates

Run `./troubleshoot-308.sh` for automated diagnosis and fix suggestions!

