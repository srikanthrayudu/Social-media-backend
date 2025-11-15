# API Gateway Configuration Guide

## Overview
The API Gateway is the single entry point for all client requests to the microservices architecture. It handles routing, authentication, rate limiting, and service discovery.

## Architecture

### Service Discovery
- Uses Netflix Eureka for service discovery
- Automatically discovers registered microservices
- Load balances requests using `lb://` prefix

### Authentication Flow
1. Client sends request with JWT token in Authorization header
2. API Gateway validates JWT token using shared secret
3. If valid, request is forwarded to downstream service
4. If invalid, request is rejected with 401 Unauthorized

## Configuration Files

### application.yml (Local Development)
- Server port: 8080
- Eureka server: http://localhost:8761/eureka/
- JWT Secret: Configured with default value (should be overridden in production)

### application-docker.yml (Docker Deployment)
- Server port: 8080
- Eureka server: http://eureka-server:8761/eureka/
- Uses container hostnames for service discovery

## Routes Configuration

All routes use the `/api/{service}/**` pattern. StripPrefix filters are applied based on backend service controller paths:

### Auth Service (`/api/auth/**`)
- **URI**: `lb://auth-service`
- **Access**: Public (no authentication required)
- **Purpose**: Login, registration, token generation
- **StripPrefix**: None (auth-service has `/api/auth` in controller)
- **Example**: `/api/auth/login` → `http://auth-service/api/auth/login`

### WebAuthn (`/api/webauthn/**`)
- **URI**: `lb://auth-service`
- **Access**: Public (no authentication required)
- **Purpose**: Passwordless authentication (WebAuthn)
- **StripPrefix**: None (auth-service has `/api/webauthn` in controller)
- **Example**: `/api/webauthn/register/options` → `http://auth-service/api/webauthn/register/options`

### User Service (`/api/users/**`)
- **URI**: `lb://user-service`
- **Access**: Authenticated (JWT required)
- **Purpose**: User profile management
- **StripPrefix**: 1 (strips `/api`, user-service has `/users` in controller)
- **Example**: `/api/users/profile` → `http://user-service/users/profile`

### Media Service (`/api/media/**`)
- **URI**: `lb://media-service`
- **Access**: Authenticated (JWT required)
- **Purpose**: Media upload, storage, retrieval
- **StripPrefix**: 1 (strips `/api`, media-service has `/media` in controller)
- **Example**: `/api/media/reels/upload` → `http://media-service/media/reels/upload`

### Feed Service (`/api/feed/**`)
- **URI**: `lb://feed-service`
- **Access**: Authenticated (JWT required)
- **Purpose**: Social feed, posts, recommendations
- **StripPrefix**: 2 (strips `/api/feed`, feed-service has no prefix in controller)
- **Example**: `/api/feed/recommend` → `http://feed-service/recommend`


## Security Configuration

### JWT Authentication
- **Secret Key**: Shared between Auth Service and API Gateway
- **Environment Variable**: `JWT_SECRET`
- **Default Value**: `a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ`
- **Header Format**: `Authorization: Bearer <token>`
- **Token Validation**: Performed by `JwtAuthFilter`

### CORS Configuration
- **Allowed Origins**: `*` (all origins)
- **Allowed Methods**: GET, POST, PUT, DELETE, OPTIONS
- **Allowed Headers**: Authorization, Content-Type, Accept, X-API-Key
- **Credentials**: Not allowed (false)

### Rate Limiting
- Implemented via `RateLimitFilter`
- Prevents abuse and DDoS attacks
- Applied after JWT authentication

### Testing Mode
- **Environment Variable**: `SECURITY_TESTING_ENABLED`
- **API Key Variable**: `SECURITY_TESTING_API_KEY`
- **Purpose**: Bypass JWT authentication for testing
- **Usage**: Add `X-API-Key` header with configured value

## Health Checks

### Actuator Endpoints
- **Health**: `/actuator/health` - Service health status
- **Info**: `/actuator/info` - Service information
- **Gateway**: `/actuator/gateway` - Gateway routes and filters

### Docker Health Check
```bash
curl -f http://localhost:8080/actuator/health
```

## Environment Variables

### Required
- `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` - Eureka server URL
- `JWT_SECRET` - JWT signing secret (must match auth-service)

### Optional
- `SPRING_PROFILES_ACTIVE` - Active Spring profile (docker/dev/prod)
- `SECURITY_TESTING_ENABLED` - Enable testing mode (default: false)
- `SECURITY_TESTING_API_KEY` - API key for testing mode

## Common Issues and Solutions

### Issue 1: JWT Token Invalid
**Symptom**: 401 Unauthorized errors
**Cause**: JWT secret mismatch between API Gateway and Auth Service
**Solution**: Ensure both services use the same `JWT_SECRET` environment variable

### Issue 2: Service Not Found
**Symptom**: 503 Service Unavailable
**Cause**: Target service not registered with Eureka
**Solution**: 
1. Check if service is running: `check-services-status.bat`
2. Verify service is registered: http://localhost:8761
3. Check Eureka configuration in target service

### Issue 3: CORS Errors
**Symptom**: Browser console shows CORS policy errors
**Cause**: Frontend origin not allowed
**Solution**: Update CORS configuration in `SecurityConfig.java`

### Issue 4: Routes Not Working
**Symptom**: 404 Not Found errors
**Cause**: Route path mismatch or StripPrefix misconfiguration
**Solution**: 
1. Verify route pattern matches request path
2. Check StripPrefix value matches backend service controller:
   - Auth/WebAuthn: No StripPrefix (controller has `/api/auth` or `/api/webauthn`)
   - User/Media: StripPrefix=1 (controller has `/users` or `/media`)
   - Feed: StripPrefix=2 (controller has no prefix)
3. Test with: `/actuator/gateway/routes`

## Testing Routes

### Check All Routes
```bash
curl http://localhost:8080/actuator/gateway/routes
```

### Test Auth Service (Public)
```bash
curl http://localhost:8080/api/auth/health
```

### Test Protected Service (Requires JWT)
```bash
curl -H "Authorization: Bearer <your-jwt-token>" http://localhost:8080/api/users/profile
```

## Service Dependencies

```
API Gateway (8080)
├── Eureka Server (8761) - Service Discovery
├── Auth Service (8084) - Authentication
├── User Service (8081) - User Management
├── Media Service (8082) - Media Storage
├── Feed Service (8083) - Social Feed
└── Messaging Service (TBD) - Real-time Messaging
```

## Port Assignments
└── Feed Service (8083) - Social Feed
|---------|------|----------|
| API Gateway | 8080 | HTTP |
| Eureka Server | 8761 | HTTP |
| User Service | 8081 | HTTP |
| Media Service | 8082 | HTTP |
| Feed Service | 8083 | HTTP |
| Auth Service | 8084 | HTTP |
| ML Model | 5000 | HTTP |

## Best Practices

1. **Always use environment variables for secrets** - Never hardcode JWT secrets
2. **Keep JWT secrets synchronized** - Auth Service and API Gateway must share the same secret
3. **Use HTTPS in production** - Add SSL/TLS termination at API Gateway
4. **Monitor gateway metrics** - Use Actuator endpoints for monitoring
5. **Implement circuit breakers** - Add Resilience4j for fault tolerance
6. **Set proper timeouts** - Configure connection and response timeouts
7. **Enable request logging** - For debugging and audit trails
8. **Use service mesh for production** - Consider Istio or Linkerd for advanced features

## Production Considerations

### Security
- [ ] Change default JWT secret to a strong, random value
- [ ] Enable HTTPS with valid SSL certificates
- [ ] Restrict CORS to specific frontend origins
- [ ] Implement rate limiting with Redis backend
- [ ] Add IP whitelisting for sensitive endpoints
- [ ] Enable request/response encryption

### Performance
- [ ] Configure connection pooling
- [ ] Set appropriate timeouts
- [ ] Enable response caching
- [ ] Implement circuit breakers
- [ ] Add load balancing strategy

### Monitoring
- [ ] Integrate with distributed tracing (Zipkin/Jaeger)
- [ ] Add custom metrics and dashboards
- [ ] Configure alerting for failures
- [ ] Enable audit logging
- [ ] Set up health check monitoring

## References

- [Spring Cloud Gateway Documentation](https://spring.io/projects/spring-cloud-gateway)
- [Netflix Eureka Documentation](https://github.com/Netflix/eureka/wiki)
- [JWT Best Practices](https://tools.ietf.org/html/rfc8725)
- [API Gateway Pattern](https://microservices.io/patterns/apigateway.html)

