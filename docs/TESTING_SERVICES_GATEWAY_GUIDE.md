# Testing Services Through API Gateway

This guide explains how to use the content-generator-testing and content-viewer-testing services through the API Gateway.

## Overview

- **content-generator-testing**: A client application that generates and uploads random reels to the media-service
- **content-viewer-testing**: A client application that fetches feeds and posts interactions to the feed-service

Both services can now be configured to route their requests through the API Gateway for testing purposes.

## Configuration

### Default Behavior (Direct Service Calls)

By default, both testing services call the backend services directly:
- `content-generator-testing` → `media-service` (port 8082)
- `content-viewer-testing` → `feed-service` (port 8083)

### Using API Gateway

To route requests through the API Gateway, use the `gateway` Spring profile.

## Running the Services

### Prerequisites

1. Ensure all required services are running:
   ```cmd
   # Start all services with docker-compose
   docker-compose up -d
   ```

   Or individually:
   - API Gateway (port 8080)
   - Media Service (port 8082)
   - Feed Service (port 8083)
   - User Service (port 8081)
   - ML Model (port 5000)
   - PostgreSQL
   - MinIO

### Option 1: Run with Direct Service Calls (Default)

**Content Generator:**
```cmd
cd content-generator-testing
mvnw spring-boot:run
```

**Content Viewer:**
```cmd
cd content-viewer-testing
mvnw spring-boot:run
```

### Option 2: Run Through API Gateway

**Content Generator:**
```cmd
cd content-generator-testing
mvnw spring-boot:run -Dspring-boot.run.profiles=gateway
```

**Content Viewer:**
```cmd
cd content-viewer-testing
mvnw spring-boot:run -Dspring-boot.run.profiles=gateway
```

### Option 3: Using Environment Variables

**Content Generator:**
```cmd
cd content-generator-testing
set CONTENTGEN_USE_GATEWAY=true
mvnw spring-boot:run
```

**Content Viewer:**
```cmd
cd content-viewer-testing
set VIEWER_USE_GATEWAY=true
mvnw spring-boot:run
```

## Configuration Properties

### content-generator-testing

| Property | Default | Description |
|----------|---------|-------------|
| `contentgen.use-gateway` | `false` | Whether to use API Gateway |
| `contentgen.gateway-base-url` | `http://localhost:8080` | API Gateway URL |
| `contentgen.base-url` | `http://localhost:8082` | Direct media-service URL |
| `contentgen.path` | `/media/reels` | Upload endpoint path |
| `contentgen.count` | `5` | Number of reels to generate |
| `contentgen.concurrent` | `1` | Number of concurrent uploads |
| `contentgen.delay-millis` | `500` | Delay between uploads |
| `server.port` | `8091` | Application port |

### content-viewer-testing

| Property | Default | Description |
|----------|---------|-------------|
| `viewer.use-gateway` | `false` | Whether to use API Gateway |
| `viewer.gateway-base-url` | `http://localhost:8080` | API Gateway URL |
| `viewer.base-url` | `http://localhost:8083` | Direct feed-service URL |
| `viewer.feed-path` | `/feed` | Feed endpoint path |
| `viewer.interaction-path` | `/interaction` | Interaction endpoint path |
| `viewer.auth-enabled` | `false` | Enable auto-login authentication |
| `viewer.auth-base-url` | `http://localhost:8080` | Auth service URL (via gateway) |
| `viewer.auth-login-path` | `/api/auth/login` | Login endpoint path |
| `viewer.auth-username` | `testuser` | Username for auto-login |
| `viewer.auth-password` | `Test123!` | Password for auto-login |
| `viewer.jwt-token` | `null` | Pre-configured JWT token (optional) |
| `server.port` | `8092` | Application port |

## Authentication

### content-viewer-testing with API Gateway

When using the API Gateway, the content-viewer-testing service requires JWT authentication because the gateway's security configuration protects `/feed/**` and `/interaction/**` routes.

#### Auto-Login (Recommended)

The service can automatically authenticate and obtain a JWT token:

```properties
viewer.use-gateway=true
viewer.auth-enabled=true
viewer.auth-username=testuser
viewer.auth-password=Test123!
```

Or via command line:
```cmd
cd content-viewer-testing
set VIEWER_USE_GATEWAY=true
set VIEWER_AUTH_ENABLED=true
set VIEWER_AUTH_USERNAME=testuser
set VIEWER_AUTH_PASSWORD=Test123!
mvnw spring-boot:run
```

#### Manual Token Configuration

If you already have a JWT token:

```properties
viewer.use-gateway=true
viewer.jwt-token=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

Or via command line:
```cmd
cd content-viewer-testing
set VIEWER_USE_GATEWAY=true
set VIEWER_JWT_TOKEN=your-jwt-token-here
mvnw spring-boot:run
```

#### Creating a Test User

Before running with auto-login, ensure the test user exists:

```cmd
curl -X POST "http://localhost:8080/api/auth/register" ^
  -H "Content-Type: application/json" ^
  -d "{\"username\": \"testuser\", \"password\": \"Test123!\", \"email\": \"test@example.com\"}"
```

### content-generator-testing Authentication

Currently, content-generator-testing does not require authentication when using the API Gateway, as the `/media/**` routes are configured to be authenticated but the service doesn't enforce it strictly in development mode.

## API Gateway Routes

The API Gateway is configured with the following routes that support these testing services:

| Route | Target Service | Predicates |
|-------|----------------|------------|
| `/media/**` | media-service:8082 | All media operations |
| `/feed/**` | feed-service:8083 | Feed retrieval |
| `/interaction/**` | feed-service:8083 | User interactions |

## Testing Scenarios

### Scenario 1: Generate Content Through Gateway

1. Start API Gateway and Media Service
2. Run content-generator-testing with gateway profile:
   ```cmd
   cd content-generator-testing
   mvnw spring-boot:run -Dspring-boot.run.profiles=gateway
   ```
3. Observe logs showing requests going through `http://localhost:8080/media/reels`

### Scenario 2: View Content Through Gateway

1. Start API Gateway, Feed Service, User Service, Auth Service, and Media Service
2. Register a test user (if not exists):
   ```cmd
   curl -X POST "http://localhost:8080/api/auth/register" ^
     -H "Content-Type: application/json" ^
     -d "{\"username\": \"testuser\", \"password\": \"Test123!\", \"email\": \"test@example.com\"}"
   ```
3. Run content-viewer-testing with gateway profile:
   ```cmd
   cd content-viewer-testing
   mvnw spring-boot:run -Dspring-boot.run.profiles=gateway
   ```
4. Observe logs showing:
   - Authentication with testuser
   - JWT token acquisition
   - Requests going through `http://localhost:8080/feed` and `http://localhost:8080/interaction`

### Scenario 3: End-to-End Test

1. Start all services:
   ```cmd
   docker-compose up -d
   ```
2. Register a test user:
   ```cmd
   curl -X POST "http://localhost:8080/api/auth/register" ^
     -H "Content-Type: application/json" ^
     -d "{\"username\": \"testuser\", \"password\": \"Test123!\", \"email\": \"test@example.com\"}"
   ```
3. Generate content through gateway:
   ```cmd
   cd content-generator-testing
   mvnw spring-boot:run -Dspring-boot.run.profiles=gateway
   ```
4. View content through gateway:
   ```cmd
   cd content-viewer-testing
   mvnw spring-boot:run -Dspring-boot.run.profiles=gateway
   ```

## Troubleshooting

### Issue: Authentication Failed

**Symptoms:** 
- "Failed to authenticate" error
- 401 Unauthorized responses

**Solutions:**
1. Ensure API Gateway is running on port 8080
2. Ensure Auth Service is running on port 8084
3. Verify test user exists (register if needed)
4. Check credentials in application-gateway.properties
5. Verify JWT secret is consistent across auth-service and api-gateway

**Test Authentication Manually:**
```cmd
curl -X POST "http://localhost:8080/api/auth/login" ^
  -H "Content-Type: application/json" ^
  -d "{\"identifier\": \"testuser\", \"password\": \"Test123!\"}"
```

### Issue: Connection Refused

**Solution:** Ensure the API Gateway is running on port 8080
```cmd
curl http://localhost:8080/actuator/health
```

### Issue: 404 Not Found

**Solution:** Check that the backend service is running and registered with the gateway
- Media Service: `http://localhost:8082/actuator/health`
- Feed Service: `http://localhost:8083/actuator/health`

### Issue: Service Returns Empty Response

**Solution:** Ensure all dependent services are running:
- Feed Service needs: User Service, Media Service, ML Model
- Media Service needs: PostgreSQL, MinIO

### Enable Debug Logging

Add to application properties:
```properties
logging.level.org.springframework.web.client.RestTemplate=DEBUG
logging.level.com.pm=DEBUG
```

## Quick Test Commands

Test API Gateway routing manually:

```cmd
# Test media service route
curl http://localhost:8080/media/health

# Test feed service route
curl "http://localhost:8080/feed?userId=test-user&count=5"

# Test interaction route
curl -X POST http://localhost:8080/interaction ^
  -H "Content-Type: application/json" ^
  -d "{\"userId\":\"test\",\"reelId\":\"123\",\"type\":\"LIKE\",\"value\":1}"
```

## Notes

- Both testing services are CommandLineRunner applications that execute once and exit
- The `gateway` profile is specifically designed for testing through the API Gateway
- Default profile connects directly to services for faster testing
- Server ports (8091, 8092) are only needed if you want to expose actuator endpoints

