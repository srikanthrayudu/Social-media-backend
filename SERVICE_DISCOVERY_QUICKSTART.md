# Service Discovery Quick Reference

## Quick Start

### 1. Build and Start All Services
```bash
build-and-start-with-eureka.bat
```

### 2. Access Eureka Dashboard
```
http://localhost:8761
```

### 3. Verify Services Registered
Check the Eureka dashboard - all services should show as UP within 30-60 seconds.

## Service URLs

| Service | Port | Eureka Name | Status |
|---------|------|-------------|--------|
| Eureka Server | 8761 | N/A | Dashboard |
| API Gateway | 8080 | api-gateway | Routes to services |
| User Service | 8081 | user-service | Registered |
| Media Service | 8082 | media-service | Registered |
| Feed Service | 8083 | feed-service | Registered |
| Auth Service | 8084 | auth-service | Registered |

## Eureka Endpoints

### Dashboard
```
http://localhost:8761
```

### API Endpoints
```
GET  http://localhost:8761/eureka/apps           - All registered services
GET  http://localhost:8761/eureka/apps/{service} - Specific service
POST http://localhost:8761/eureka/apps/{service} - Register instance
PUT  http://localhost:8761/eureka/apps/{service}/{instanceId} - Heartbeat
```

### Health Check
```
http://localhost:8761/actuator/health
```

## API Gateway Routes

All routes now use service discovery (`lb://` prefix):

```yaml
/users/**       → lb://user-service
/media/**       → lb://media-service
/feed/**        → lb://feed-service
/recommend/**   → lb://feed-service
/interaction/** → lb://feed-service
/api/auth/**    → lb://auth-service
/api/webauthn/**→ lb://auth-service
```

## Testing Service Discovery

### 1. Check Eureka Dashboard
```bash
# Open in browser
start http://localhost:8761
```

### 2. Test Gateway Routing
```bash
# Should route through Eureka to user-service
curl http://localhost:8080/users

# Should route through Eureka to media-service
curl http://localhost:8080/media

# Should route through Eureka to feed-service
curl http://localhost:8080/feed
```

### 3. Check Service Registration
```bash
# List all registered services
curl http://localhost:8761/eureka/apps

# Check specific service
curl http://localhost:8761/eureka/apps/user-service
```

## Environment Variables

### Eureka Server
```yaml
SPRING_PROFILES_ACTIVE: docker
SERVER_PORT: 8761
```

### All Services
```yaml
SPRING_APPLICATION_NAME: service-name
EUREKA_CLIENT_SERVICEURL_DEFAULTZONE: http://eureka-server:8761/eureka/
EUREKA_CLIENT_ENABLED: "true"
EUREKA_INSTANCE_PREFER_IP_ADDRESS: "true"
```

## Common Commands

### Docker Compose
```bash
# Start all services
docker-compose up -d

# Start only Eureka
docker-compose up -d eureka-server

# View logs
docker-compose logs -f eureka-server
docker-compose logs -f api-gateway

# Restart a service
docker-compose restart user-service

# Stop all services
docker-compose down
```

### Check Service Status
```bash
# Check if container is running
docker ps | grep sb_

# Check service logs
docker logs sb_eureka_server
docker logs sb_user_service
docker logs sb_api_gateway

# Check service health
curl http://localhost:8761/actuator/health
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
```

## Troubleshooting

### Service Not Showing in Eureka
1. Check `EUREKA_CLIENT_ENABLED` is `"true"`
2. Verify Eureka server is running: `docker ps | grep eureka`
3. Check service logs: `docker logs sb_service_name`
4. Wait 30 seconds for registration

### Gateway Can't Route to Service
1. Check service is UP in Eureka dashboard
2. Verify route uses `lb://` prefix
3. Check `EUREKA_CLIENT_FETCH_REGISTRY` is true
4. Restart gateway: `docker-compose restart api-gateway`

### Connection Refused
1. Ensure Eureka starts before services
2. Check docker network: `docker network inspect social-backend_default`
3. Verify service URLs in configuration
4. Check container DNS resolution

## Service Discovery Flow

```
1. Service Starts
   ↓
2. Reads EUREKA_CLIENT_SERVICEURL_DEFAULTZONE
   ↓
3. Registers with Eureka Server
   ↓
4. Sends Heartbeat Every 30s
   ↓
5. API Gateway Fetches Registry
   ↓
6. Gateway Routes using lb://service-name
   ↓
7. Spring Cloud LoadBalancer Picks Instance
   ↓
8. Request Forwarded to Service
```

## Maven Dependencies Added

### Eureka Server (eureka-server/pom.xml)
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-server</artifactId>
</dependency>
```

### All Services (pom.xml)
```xml
<properties>
    <spring-cloud.version>2025.0.0</spring-cloud.version>
</properties>

<dependencies>
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
    </dependency>
</dependencies>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-dependencies</artifactId>
            <version>${spring-cloud.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

## Code Changes

### API Gateway (ApiGatewayApplication.java)
```java
@SpringBootApplication
@EnableDiscoveryClient  // ← Added
public class ApiGatewayApplication {
    // ...
}
```

### Route Configuration (application-docker.yml)
```yaml
# Before
uri: http://user-service:8081

# After
uri: lb://user-service  # ← Changed to use load balancer
```

## Key Benefits

✅ **Dynamic Service Discovery** - No hard-coded URLs
✅ **Load Balancing** - Automatic distribution across instances
✅ **Health Monitoring** - Automatic detection of unhealthy services
✅ **Scalability** - Easy to add/remove service instances
✅ **Fault Tolerance** - Automatic failover to healthy instances

## Next Steps

1. **Test the Setup**: Use the build script and verify all services register
2. **Scale Services**: Try running multiple instances
3. **Monitor Health**: Watch the Eureka dashboard
4. **Review Logs**: Check for any registration issues

## Documentation

- [Service Discovery Guide](./docs/SERVICE_DISCOVERY_GUIDE.md) - Complete guide
- [Eureka Server README](eureka-service/README.md) - Server details
- [API Gateway README](./api-gateway/README.md) - Gateway configuration
- [Architecture Guide](./docs/ARCHITECTURE.md) - Overall architecture

## Support

For issues or questions:
1. Check the troubleshooting section above
2. Review service logs
3. Verify configuration in docker-compose.yml
4. Check Eureka dashboard for service status

