# API Gateway

Spring Cloud API Gateway - Single entry point for all microservices.

## Current Status
✅ **FULLY CONFIGURED AND OPERATIONAL**

- Spring Boot app with complete Gateway route configuration
- Eureka Client enabled for service discovery
- JWT authentication configured
- Security filters implemented (JWT, Rate Limiting, Testing Mode)
- All microservice routes configured (4 services)
- CORS and actuator endpoints enabled

See [API_GATEWAY_CONFIGURATION.md](./API_GATEWAY_CONFIGURATION.md) for comprehensive documentation.

## Tech Stack
- Java 25
- Spring Boot 3.5.6
- Spring Cloud 2025.0.0 (Gateway MVC Server)
- Spring Cloud Netflix Eureka Client
- Spring Security with JWT
- SpringDoc OpenAPI 2.6.0

## Configured Routes

All routes are accessible via `/api/{service}/**` pattern:

| Route | Target Service | Port | Authentication |
|-------|---------------|------|----------------|
| `/api/auth/**` | Auth Service | 8084 | Public |
| `/api/users/**` | User Service | 8081 | Required |
| `/api/media/**` | Media Service | 8082 | Required |
| `/api/feed/**` | Feed Service | 8083 | Required |

**Note:** Messaging service is not included as it's not fully developed yet.

## Getting Started

### Prerequisites
- JDK 25
- Eureka Server running on port 8761

### Run Locally (Windows)

```cmd
cd api-gateway
mvnw.cmd spring-boot:run
```

Gateway will start on port 8080.

### Run with Docker

```cmd
docker-compose up api-gateway
```

## Configuration

### Environment Variables

**Required:**
- `JWT_SECRET` - Must match auth-service secret (default provided for dev)
- `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` - Eureka server URL

**Optional:**
- `SPRING_PROFILES_ACTIVE` - Active profile (default: none, use 'docker' for containers)
- `SECURITY_TESTING_ENABLED` - Enable testing mode (default: false)
- `SECURITY_TESTING_API_KEY` - API key for bypass authentication

## Health Check

```cmd
curl http://localhost:8080/actuator/health
```

## View Routes

```cmd
curl http://localhost:8080/actuator/gateway/routes
```

## Authentication

Protected routes require JWT token in Authorization header:

```
Authorization: Bearer <your-jwt-token>
```

Get token from auth service:
```cmd
curl -X POST http://localhost:8080/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"demo\",\"password\":\"demo\"}"
```

## Documentation

- **[API Gateway Configuration Guide](./API_GATEWAY_CONFIGURATION.md)** - Complete configuration documentation
- **[Connection Fix Summary](./CONNECTION_FIX_SUMMARY.md)** - Detailed fix report
- **[Connection Verification Checklist](./CONNECTION_VERIFICATION_CHECKLIST.md)** - Testing checklist
- **[Postman Collection](./postman/)** - API testing collection

## Security Features

✅ JWT Token Validation
✅ Rate Limiting
✅ CORS Configuration
✅ Stateless Session Management
✅ Testing Mode for Development

## Monitoring

Access actuator endpoints:
- `/actuator/health` - Health status
- `/actuator/info` - Service info
- `/actuator/gateway` - Gateway routes and filters

## API Documentation

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

