# JWT Verification Quick Fix Guide

## Overview

This guide provides step-by-step instructions to add JWT verification to all microservices that currently lack it.

---

## Solution Architecture

### Shared JWT Validation Approach

We'll create a consistent JWT validation mechanism across all services:

1. **Shared Configuration**: All services use the same secret key
2. **Consistent Validation Logic**: Same JWT parsing and validation
3. **Spring Security Integration**: Proper security filter chains

---

## Step 1: Create Shared JWT Utility (Recommended)

### Option A: Copy JWT Classes to Each Service

For each service (feed-service, media-service, messaging-service), copy the JWT utility classes from auth-service or api-gateway.

### Files to Create for Each Service:

#### 1. `JwtUtil.java`
```java
package com.pm.[service].security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtUtil {

    private final SecretKey key;

    public JwtUtil(@Value("${auth.jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String validateAndGetUsername(String token) throws JwtException {
        Jws<Claims> jws = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
        return jws.getBody().getSubject();
    }

    public Long getUserId(String token) throws JwtException {
        Jws<Claims> jws = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
        return jws.getBody().get("uid", Long.class);
    }
}
```

#### 2. `JwtAuthenticationFilter.java`
```java
package com.pm.[service].security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) 
            throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                String username = jwtUtil.validateAndGetUsername(token);
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                        new User(username, "", List.of()), 
                        null, 
                        List.of()
                    );
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (Exception e) {
                // Invalid token - continue without authentication
                logger.debug("JWT validation failed: " + e.getMessage());
            }
        }
        
        filterChain.doFilter(request, response);
    }
}
```

#### 3. `SecurityConfig.java`
```java
package com.pm.[service].config;

import com.pm.[service].security.JwtAuthenticationFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.security", name = "enabled", havingValue = "false", matchIfMissing = false)
    SecurityFilterChain permitAllFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(registry -> registry.anyRequest().permitAll());
        return http.build();
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.security", name = "enabled", havingValue = "true", matchIfMissing = true)
    SecurityFilterChain securedFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(registry -> registry
                .requestMatchers("/actuator/**", "/actuator/health/**").permitAll()
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/webhook/**").permitAll() // Webhook endpoints use different auth
                .anyRequest().authenticated())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
```

---

## Step 2: Update Dependencies

### Add to each service's `pom.xml`:

```xml
<!-- Spring Security -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<!-- JWT -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.3</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
```

---

## Step 3: Update Application Properties

### Feed Service (`feed-service/src/main/resources/application.properties`)

Add:
```properties
# Security Configuration
app.security.enabled=${APP_SECURITY_ENABLED:true}

# JWT Secret (must match auth-service)
auth.jwt.secret=${AUTH_JWT_SECRET:a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ}
```

### Media Service (`media-service/src/main/resources/application.properties`)

Add:
```properties
# Security Configuration
app.security.enabled=${APP_SECURITY_ENABLED:true}

# JWT Secret (must match auth-service)
auth.jwt.secret=${AUTH_JWT_SECRET:a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ}
```

### Messaging Service (`messaging-service/src/main/resources/application.properties`)

Add:
```properties
# Security Configuration
app.security.enabled=${APP_SECURITY_ENABLED:true}

# JWT Secret (must match auth-service)
auth.jwt.secret=${AUTH_JWT_SECRET:a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ}
```

---

## Step 4: Update Docker Compose

### Add to each service in `docker-compose.yml`:

```yaml
feed-service:
  environment:
    - AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ
    - APP_SECURITY_ENABLED=true

media-service:
  environment:
    - AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ
    - APP_SECURITY_ENABLED=true

messaging-service:
  environment:
    - AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ
    - APP_SECURITY_ENABLED=true
```

---

## Step 5: Fix API Gateway Secret Key

### Update `api-gateway/src/main/resources/application.yml`

Change:
```yaml
security:
  jwt:
    secret: ${JWT_SECRET:a-very-long-secret-key...}
```

To:
```yaml
security:
  jwt:
    secret: ${AUTH_JWT_SECRET:a-very-long-secret-key...}
```

### Update API Gateway Filter

Change constructor in `JwtAuthFilter.java`:
```java
public JwtAuthFilter(@Value("${auth.jwt.secret}") String secret) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
}
```

### Update `docker-compose.yml`

Change:
```yaml
api-gateway:
  environment:
    - JWT_SECRET=...
```

To:
```yaml
api-gateway:
  environment:
    - AUTH_JWT_SECRET=...
```

---

## Step 6: Fix User Service

### Update `user-service/src/main/java/com/pm/userservice/infrastructure/config/SecurityConfig.java`

Replace OAuth2 configuration with manual JWT validation (same as other services):

```java
package com.pm.userservice.infrastructure.config;

import com.pm.userservice.security.JwtAuthenticationFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.security", name = "enabled", havingValue = "false", matchIfMissing = false)
    SecurityFilterChain permitAllFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(registry -> registry.anyRequest().permitAll());
        return http.build();
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.security", name = "enabled", havingValue = "true", matchIfMissing = true)
    SecurityFilterChain securedFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(registry -> registry
                .requestMatchers("/actuator/**").permitAll()
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/webhook/**").permitAll()
                .anyRequest().authenticated())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
```

Create JWT utility classes (same as other services).

Update `application.properties`:
```properties
# Security: enabled by default in production
app.security.enabled=${APP_SECURITY_ENABLED:true}

# JWT Secret (must match auth-service)
auth.jwt.secret=${AUTH_JWT_SECRET:a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ}
```

---

## Step 7: Testing

### Test 1: Direct Service Access (Should Fail)

```bash
# These should now return 401 Unauthorized
curl -v http://localhost:8083/feed
curl -v http://localhost:8082/media
curl -v http://localhost:8087/api/conversations
```

### Test 2: Access with Valid Token (Should Succeed)

```bash
# Get token
TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"test"}' | jq -r '.token')

# Test through API Gateway
curl http://localhost:8080/api/feed \
  -H "Authorization: Bearer $TOKEN"

# Test direct service access with token (should still fail from outside)
curl http://localhost:8083/feed \
  -H "Authorization: Bearer $TOKEN"
```

### Test 3: Health Endpoints (Should Always Work)

```bash
# Health checks should not require authentication
curl http://localhost:8083/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8087/actuator/health
```

---

## Step 8: Environment-Specific Configuration

### Development (Local)
```bash
export APP_SECURITY_ENABLED=false  # Disable for easier local testing
```

### Production
```bash
export APP_SECURITY_ENABLED=true
export AUTH_JWT_SECRET="your-production-secret-here"
```

---

## Rollout Strategy

### Phase 1: Preparation
1. ✅ Review this guide
2. ✅ Understand security implications
3. ✅ Plan rollout timing

### Phase 2: Implementation
1. Add dependencies to all services
2. Copy security classes to each service
3. Update application.properties
4. Update SecurityConfig classes

### Phase 3: Testing
1. Test locally with security disabled
2. Test locally with security enabled
3. Test API Gateway + service integration
4. Test direct service access (should fail)

### Phase 4: Deployment
1. Update Docker Compose files
2. Rebuild Docker images
3. Test in staging environment
4. Deploy to production

---

## Quick Commands

### Rebuild Services
```bash
# Rebuild all services
./rebuild-docker-images.sh

# Or rebuild individually
cd feed-service && mvn clean package && cd ..
cd media-service && mvn clean package && cd ..
cd messaging-service && mvn clean package && cd ..
cd user-service && mvn clean package && cd ..
cd api-gateway && mvn clean package && cd ..
```

### Start Services
```bash
docker-compose down
docker-compose up -d
docker-compose logs -f
```

---

## Troubleshooting

### Issue: 401 Unauthorized on all requests

**Cause:** JWT secret mismatch between auth-service and other services

**Fix:** Ensure `AUTH_JWT_SECRET` is the same across all services

### Issue: Services don't start after adding security

**Cause:** Missing dependencies or compilation errors

**Fix:** 
```bash
cd <service>
mvn clean install
# Check for errors
```

### Issue: Webhook endpoints return 401

**Cause:** Webhook endpoints should not require JWT authentication

**Fix:** Add webhook paths to permitAll in SecurityConfig:
```java
.requestMatchers("/webhook/**").permitAll()
```

---

## Security Checklist

- [ ] All services have JWT dependencies
- [ ] All services have JWT utility classes
- [ ] All services have SecurityConfig
- [ ] All services use the same secret key
- [ ] API Gateway uses consistent secret key variable
- [ ] Docker Compose has AUTH_JWT_SECRET for all services
- [ ] Health endpoints are publicly accessible
- [ ] Webhook endpoints are exempt from JWT validation
- [ ] User service fixed to use manual JWT validation
- [ ] Tested direct service access (should fail)
- [ ] Tested API Gateway access (should succeed with valid token)
- [ ] Production secrets are different from defaults

---

## Next Steps

After implementing JWT verification:

1. **Network Policies**: Implement network isolation to prevent direct service access
2. **Service Mesh**: Consider Istio or Linkerd for mutual TLS
3. **Secret Rotation**: Implement secret rotation strategy
4. **Monitoring**: Add metrics for authentication failures
5. **Rate Limiting**: Implement rate limiting per user
6. **Token Refresh**: Implement refresh token mechanism

