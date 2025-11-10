# Eureka Service Discovery Server

This is the Netflix Eureka Service Discovery server for the social media platform microservices architecture.

## Overview

Eureka Server acts as a service registry where all microservices register themselves upon startup. This enables:
- **Dynamic Service Discovery**: Services can find each other without hard-coded URLs
- **Load Balancing**: Client-side load balancing through Ribbon/Spring Cloud LoadBalancer
- **Health Monitoring**: Automatic health checks and service deregistration
- **Fault Tolerance**: Services can discover alternative instances if one fails

## Architecture

The Eureka server is the central component in the service discovery pattern:

```
┌─────────────────────┐
│  Eureka Server      │
│   (Port 8761)       │
└──────────┬──────────┘
           │
           │ Registration & Heartbeats
           │
     ┌─────┴─────────────────────┬──────────────┬──────────────┐
     │                           │              │              │
┌────▼─────┐              ┌─────▼─────┐  ┌────▼─────┐  ┌────▼─────┐
│ API      │              │   User    │  │  Media   │  │   Feed   │
│ Gateway  │◄────────────►│  Service  │  │ Service  │  │ Service  │
└──────────┘   Discovery  └───────────┘  └──────────┘  └──────────┘
```

## Registered Services

The following services register with Eureka:
- **api-gateway** (Port 8080) - API Gateway with routing
- **user-service** (Port 8081) - User management
- **media-service** (Port 8082) - Media storage and retrieval
- **feed-service** (Port 8083) - Content feed and recommendations
- **auth-service** (Port 8084) - Authentication and authorization

## Configuration

### Local Development
- URL: `http://localhost:8761`
- Dashboard: `http://localhost:8761`
- Eureka clients connect to: `http://localhost:8761/eureka/`

### Docker Environment
- URL: `http://eureka-server:8761`
- Eureka clients connect to: `http://eureka-server:8761/eureka/`

## Running the Server

### Local Development
```bash
./mvnw spring-boot:run
```

### Docker
```bash
docker-compose up eureka-server
```

## Monitoring

Access the Eureka Dashboard at:
- Local: http://localhost:8761
- Docker: http://localhost:8761 (if port is exposed)

The dashboard shows:
- Registered services and their instances
- Service health status
- Last heartbeat time
- Available zones

## Configuration Properties

Key configuration properties in `application.yml`:

```yaml
eureka:
  client:
    register-with-eureka: false  # Server doesn't register with itself
    fetch-registry: false         # Server doesn't fetch registry
  server:
    enable-self-preservation: false  # Disabled for development
    eviction-interval-timer-in-ms: 5000  # Check for dead services every 5s
```

## Health Checks

Health endpoint: `http://localhost:8761/actuator/health`

Response:
```json
{
  "status": "UP"
}
```

## Service Registration Example

Services register automatically with the following configuration:

```yaml
eureka:
  client:
    service-url:
      defaultZone: http://eureka-server:8761/eureka/
    register-with-eureka: true
    fetch-registry: true
  instance:
    prefer-ip-address: true
```

## Troubleshooting

### Service Not Appearing in Dashboard
1. Check service logs for registration errors
2. Verify `EUREKA_CLIENT_ENABLED` is set to `true`
3. Ensure Eureka server is running and accessible
4. Check network connectivity between containers

### Service Shows as DOWN
1. Check service health endpoint
2. Verify heartbeat configuration
3. Review service logs for errors

### Connection Refused
1. Ensure Eureka server is started before services
2. Check docker-compose dependencies
3. Verify network configuration

## Dependencies

Maven dependencies required:
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-server</artifactId>
</dependency>
```

## Spring Boot Version
- Spring Boot: 3.5.6
- Spring Cloud: 2025.0.0
- Java: 25

## Related Documentation
- [Netflix Eureka Documentation](https://github.com/Netflix/eureka/wiki)
- [Spring Cloud Netflix](https://spring.io/projects/spring-cloud-netflix)
- API Gateway README for routing with service discovery

