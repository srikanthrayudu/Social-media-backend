# Service Discovery Architecture Guide

## Overview

This document describes the service discovery architecture implemented using Netflix Eureka in the social media platform.

## Table of Contents
1. [Architecture Overview](#architecture-overview)
2. [Components](#components)
3. [How It Works](#how-it-works)
4. [Configuration](#configuration)
5. [API Gateway Integration](#api-gateway-integration)
6. [Service Registration](#service-registration)
7. [Load Balancing](#load-balancing)
8. [Health Checks](#health-checks)
9. [Troubleshooting](#troubleshooting)

## Architecture Overview

The platform uses **Netflix Eureka** for service discovery, enabling dynamic service registration and discovery without hard-coded service URLs.

```mermaid
graph TB
    subgraph "Service Discovery Architecture"
        ES[Eureka Server<br/>:8761]
        
        subgraph "Services"
            AG[API Gateway<br/>:8080]
            US[User Service<br/>:8081]
            MS[Media Service<br/>:8082]
            FS[Feed Service<br/>:8083]
            AS[Auth Service<br/>:8084]
        end
        
        AG -->|Register & Heartbeat| ES
        US -->|Register & Heartbeat| ES
        MS -->|Register & Heartbeat| ES
        FS -->|Register & Heartbeat| ES
        AS -->|Register & Heartbeat| ES
        
        AG -->|Fetch Registry| ES
        AG -->|Route via lb://| US
        AG -->|Route via lb://| MS
        AG -->|Route via lb://| FS
        AG -->|Route via lb://| AS
    end
```

## Components

### 1. Eureka Server
**Location**: `eureka-server/`
**Port**: 8761
**Purpose**: Central service registry

**Key Features**:
- Service registration endpoint
- Health monitoring dashboard
- Service instance management
- Registry synchronization

### 2. Eureka Clients
All microservices act as Eureka clients:
- **api-gateway**: Routes requests using service names
- **user-service**: Registers as `user-service`
- **media-service**: Registers as `media-service`
- **feed-service**: Registers as `feed-service`
- **auth-service**: Registers as `auth-service`

## How It Works

### 1. Service Startup
```
1. Service starts
2. Reads eureka.client.service-url.defaultZone
3. Registers with Eureka Server
4. Sends metadata (hostname, port, health URL)
```

### 2. Service Registration
```yaml
Service Registration Payload:
- Service Name (spring.application.name)
- Instance ID (hostname:service-name:port)
- IP Address / Hostname
- Port Number
- Health Check URL
- Status Page URL
- Metadata
```

### 3. Heartbeat Mechanism
```
Every 30 seconds:
  Service → Eureka: "I'm alive" (Heartbeat)
  
If no heartbeat for 90 seconds:
  Eureka marks service as DOWN
  Eureka removes service after 3 minutes
```

### 4. Service Discovery
```
Client needs to call a service:
1. Fetches registry from Eureka
2. Uses service name instead of URL
3. Spring Cloud LoadBalancer picks instance
4. Makes HTTP request to selected instance
```

## Configuration

### Eureka Server Configuration

**application.yml** (Local):
```yaml
spring:
  application:
    name: eureka-server

server:
  port: 8761

eureka:
  instance:
    hostname: localhost
  client:
    register-with-eureka: false
    fetch-registry: false
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

**application-docker.yml**:
```yaml
spring:
  application:
    name: eureka-server

eureka:
  instance:
    hostname: eureka-server
    prefer-ip-address: true
  client:
    service-url:
      defaultZone: http://eureka-server:8761/eureka/
```

### Eureka Client Configuration

**For all services** (via environment variables in docker-compose.yml):
```yaml
environment:
  SPRING_APPLICATION_NAME: service-name
  EUREKA_CLIENT_SERVICEURL_DEFAULTZONE: http://eureka-server:8761/eureka/
  EUREKA_CLIENT_ENABLED: "true"
  EUREKA_INSTANCE_PREFER_IP_ADDRESS: "true"
```

### Maven Dependencies

**For Eureka Server** (eureka-server/pom.xml):
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-server</artifactId>
</dependency>
```

**For Eureka Clients** (all services):
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
```

## API Gateway Integration

### Before Service Discovery
Hard-coded URLs in routes:
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: users
          uri: http://user-service:8081  # Hard-coded
          predicates:
            - Path=/users/**
```

### After Service Discovery
Load-balanced routes using service names:
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: users
          uri: lb://user-service  # Load-balanced via Eureka
          predicates:
            - Path=/users/**
      discovery:
        locator:
          enabled: true
          lower-case-service-id: true
```

**Key Changes**:
1. `uri: lb://service-name` - Uses load balancer protocol
2. Service name matches `spring.application.name` of target service
3. Gateway fetches available instances from Eureka
4. Automatically handles service scaling (multiple instances)

## Service Registration

### Enabling Eureka Client

**Option 1: Annotation** (Recommended):
```java
@SpringBootApplication
@EnableDiscoveryClient
public class ServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServiceApplication.class, args);
    }
}
```

**Option 2: Auto-configuration** (Default):
Spring Boot auto-configures Eureka client when dependency is present.

### Registration Properties

**Required**:
```yaml
spring:
  application:
    name: my-service  # Service identifier

eureka:
  client:
    service-url:
      defaultZone: http://eureka-server:8761/eureka/
```

**Optional**:
```yaml
eureka:
  instance:
    prefer-ip-address: true  # Use IP instead of hostname
    instance-id: ${spring.application.name}:${random.value}
    lease-renewal-interval-in-seconds: 30  # Heartbeat interval
    lease-expiration-duration-in-seconds: 90  # Timeout
```

## Load Balancing

### Client-Side Load Balancing

Spring Cloud LoadBalancer provides client-side load balancing:

```java
// Automatically load-balanced
@RestController
public class MyController {
    
    @Autowired
    private RestTemplate restTemplate;  // Must be @LoadBalanced
    
    public String callUserService() {
        // Spring Cloud resolves "user-service" via Eureka
        return restTemplate.getForObject(
            "http://user-service/users/1", 
            String.class
        );
    }
}
```

### Load Balancing Strategies

**Default**: Round-robin across healthy instances

**Available Strategies**:
- Round Robin (default)
- Random
- Weighted Response Time
- Availability Filtering

### Configuration
```yaml
spring:
  cloud:
    loadbalancer:
      ribbon:
        enabled: false  # Use Spring Cloud LoadBalancer
```

## Health Checks

### Service Health Endpoints

Each service must expose a health endpoint:
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info
  endpoint:
    health:
      show-details: always
```

**Health Check URL**: `http://service-host:port/actuator/health`

### Eureka Health Monitoring

Eureka monitors services through:
1. **Heartbeats**: Every 30 seconds (configurable)
2. **Health Checks**: Via `/actuator/health` endpoint
3. **Status Updates**: UP, DOWN, STARTING, OUT_OF_SERVICE

### Viewing Service Health

**Eureka Dashboard**: `http://localhost:8761`

Shows:
- Service name
- Instance count
- Status (UP/DOWN)
- Last heartbeat
- Metadata

## Troubleshooting

### Issue 1: Service Not Registering

**Symptoms**:
- Service not visible in Eureka dashboard
- Other services can't discover it

**Solutions**:
```bash
# Check if Eureka is enabled
EUREKA_CLIENT_ENABLED: "true"

# Check Eureka URL
EUREKA_CLIENT_SERVICEURL_DEFAULTZONE: http://eureka-server:8761/eureka/

# Check application name
SPRING_APPLICATION_NAME: my-service

# Check logs
docker logs sb_my_service
```

### Issue 2: Service Shows as DOWN

**Symptoms**:
- Service appears in Eureka but status is DOWN
- Requests fail with "No instances available"

**Solutions**:
```bash
# Check service health endpoint
curl http://localhost:8081/actuator/health

# Check service logs
docker logs sb_user_service

# Verify port mapping
docker ps | grep user-service

# Check heartbeat settings
eureka.instance.lease-renewal-interval-in-seconds: 30
```

### Issue 3: API Gateway Can't Route

**Symptoms**:
- Gateway returns 503 Service Unavailable
- Error: "No instances available for service-name"

**Solutions**:
```yaml
# Verify route configuration
spring:
  cloud:
    gateway:
      routes:
        - id: users
          uri: lb://user-service  # Must use lb:// prefix
          
# Check gateway is registered with Eureka
eureka:
  client:
    fetch-registry: true  # Must be true
```

### Issue 4: Delayed Service Discovery

**Symptoms**:
- Takes 30-60 seconds for service to be discoverable
- New instances not immediately available

**Solutions**:
```yaml
# Reduce cache refresh interval
eureka:
  client:
    registry-fetch-interval-seconds: 5  # Default: 30
    
# Reduce heartbeat interval
eureka:
  instance:
    lease-renewal-interval-in-seconds: 10  # Default: 30
```

## Best Practices

### 1. Service Naming
- Use lowercase with hyphens: `user-service`, `media-service`
- Match `spring.application.name` exactly in routes
- Keep names consistent across environments

### 2. Health Checks
- Always expose `/actuator/health` endpoint
- Include custom health indicators for dependencies
- Return detailed health status in development

### 3. Instance Metadata
```yaml
eureka:
  instance:
    metadata-map:
      version: 1.0.0
      environment: production
      zone: us-east-1
```

### 4. Graceful Shutdown
```yaml
eureka:
  client:
    enabled: true
    
management:
  endpoint:
    shutdown:
      enabled: true
```

### 5. Multiple Instances
```bash
# Run multiple instances of a service
docker-compose up --scale user-service=3
```

Gateway automatically load-balances across all instances.

## Monitoring and Observability

### Eureka Dashboard
Access: `http://localhost:8761`

**Metrics Available**:
- Registered instances count
- Renewal rate (heartbeats/min)
- Registry size
- Last sync time

### Service Metrics
Each service exposes:
```
/actuator/metrics/eureka.client.registry.count
/actuator/metrics/eureka.client.heartbeat.count
```

### Logging
Enable Eureka debug logging:
```yaml
logging:
  level:
    com.netflix.eureka: DEBUG
    com.netflix.discovery: DEBUG
```

## Docker Compose Integration

### Service Dependencies
```yaml
services:
  eureka-server:
    # Starts first
    
  user-service:
    depends_on:
      - eureka-server  # Waits for Eureka
```

### Health Check
```yaml
eureka-server:
  healthcheck:
    test: ["CMD", "wget", "--spider", "http://localhost:8761/actuator/health"]
    interval: 10s
    timeout: 5s
    retries: 5
```

## Migration Guide

### From Hard-Coded URLs to Service Discovery

**Step 1**: Add Eureka client dependency
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
```

**Step 2**: Configure Eureka client
```yaml
eureka:
  client:
    service-url:
      defaultZone: http://eureka-server:8761/eureka/
```

**Step 3**: Update routes in API Gateway
```yaml
# Before
uri: http://user-service:8081

# After
uri: lb://user-service
```

**Step 4**: Enable discovery in application
```java
@EnableDiscoveryClient  // Add this annotation
```

## Related Documentation
- [Eureka Server README](../eureka-service/README.md)
- [API Gateway README](../api-gateway/README.md)
- [Microservices Communication Guide](./MICROSERVICES_COMMUNICATION.md)
- [Architecture Guide](./ARCHITECTURE.md)

