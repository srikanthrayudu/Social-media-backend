# Running Content Generator Testing Locally

## Current Status

✅ **Content Generator Service**: Running successfully locally  
✅ **Docker Services**: All healthy (auth-service, media-service, user-service, feed-service, api-gateway)  
❌ **API Gateway Routes**: Not working correctly with MVC-based Spring Cloud Gateway

## Issues Identified

### 1. API Gateway Routing Problem
The API Gateway is using `spring-cloud-starter-gateway-server-webmvc` (MVC-based) instead of the reactive gateway. The route configurations in YAML files are not being loaded properly, resulting in 404 errors for all routes.

**Symptoms:**
- `/api/auth/login` returns 404 through gateway
- `/api/media/reels` returns 404 through gateway  
- Direct access to services (e.g., http://localhost:8084/api/auth/login) works fine

### 2. Configuration Updates Made

#### Fixed Files:
1. **content-generator-testing/src/main/resources/application.properties**
   - Changed path from `/media/reels` to `/api/media/reels`

2. **content-generator-testing/src/main/resources/application-gateway.properties**
   - Changed path from `/media/reels` to `/api/media/reels`

3. **content-generator-testing/src/test/java/.../MediaServiceClientTest.java**
   - Fixed test to include 3 new parameters (language, visibility, location)

4. **api-gateway/src/main/resources/application.yml**
   - Removed `StripPrefix=2` filters from all routes
   - Services already have `/api/*` in their controller mappings

5. **api-gateway/src/main/resources/application-docker.yml**
   - Removed `StripPrefix=2` filters from all routes

## Workaround Solutions

### Option 1: Run Content Generator in Direct Mode (Bypass Gateway)

Use the `direct` profile to connect directly to services:

```bash
cd content-generator-testing

# Run with direct mode
./mvnw spring-boot:run -Dspring.profiles.active=direct \
  -Dspring-boot.run.arguments="--contentgen.enabled=true --contentgen.count=5"
```

This will:
- Connect directly to auth-service at http://localhost:8084
- Connect directly to media-service at http://localhost:8082
- Bypass the API Gateway completely

### Option 2: Use Dev Profile with Direct Service URLs

```bash
cd content-generator-testing

./mvnw spring-boot:run -DskipTests \
  -Dspring-boot.run.arguments="--contentgen.enabled=true \
  --contentgen.count=5 \
  --contentgen.use-gateway=false \
  --contentgen.base-url=http://localhost:8082 \
  --contentgen.auth-service-url=http://localhost:8084"
```

### Option 3: Fix API Gateway (Recommended for Production)

The API Gateway needs to be properly configured to work with MVC-based routing. This requires:

1. **Create a RouteLocator Bean** in Java configuration instead of relying on YAML
2. **Or** switch to reactive Spring Cloud Gateway (`spring-cloud-starter-gateway`)

Example Java-based route configuration needed:

```java
@Configuration
public class GatewayRoutesConfig {
    
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("auth-service", r -> r
                .path("/api/auth/**")
                .uri("lb://auth-service"))
            .route("media-service", r -> r
                .path("/api/media/**")
                .uri("lb://media-service"))
            .route("user-service", r -> r
                .path("/api/users/**")
                .uri("lb://user-service"))
            .route("feed-service", r -> r
                .path("/api/feed/**")
                .uri("lb://feed-service"))
            .build();
    }
}
```

## Quick Test Commands

### Test Auth Service Directly
```bash
curl -X POST http://localhost:8084/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demo","password":"demo"}'
```

Expected: Returns JWT token

### Test Media Service Health
```bash
curl http://localhost:8082/actuator/health
```

Expected: `{"status":"UP",...}`

### Run Content Generator (2 test uploads)
```bash
cd content-generator-testing
./mvnw spring-boot:run -DskipTests \
  -Dspring-boot.run.arguments="--contentgen.enabled=true --contentgen.count=2 --contentgen.use-gateway=false --contentgen.base-url=http://localhost:8082 --contentgen.auth-service-url=http://localhost:8084"
```

## Service Status

All Docker services are running and healthy:

```bash
docker ps
```

- ✅ auth-service (port 8084) - Healthy
- ✅ feed-service (port 8083) - Healthy  
- ✅ media-service (port 8082) - Healthy
- ✅ user-service (port 8081) - Healthy
- ✅ api-gateway (port 8080) - Healthy (but routes not working)
- ✅ eureka-server (port 8761) - Healthy
- ✅ ml-model (port 5000) - Healthy
- ✅ postgres-auth, postgres-media, postgres-user - Healthy
- ✅ redis - Healthy
- ✅ minio - Healthy

## Next Steps

1. **Immediate**: Use direct mode to run content generator
2. **Short-term**: Create Java-based route configuration for MVC gateway
3. **Long-term**: Consider migrating to reactive Spring Cloud Gateway for better YAML configuration support

## Files Modified

- `/content-generator-testing/src/main/resources/application.properties`
- `/content-generator-testing/src/main/resources/application-gateway.properties`
- `/content-generator-testing/src/test/java/com/pm/contentgeneratortesting/MediaServiceClientTest.java`
- `/api-gateway/src/main/resources/application.yml`
- `/api-gateway/src/main/resources/application-docker.yml`

## Date
November 11, 2025

