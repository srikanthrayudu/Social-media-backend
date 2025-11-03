# Service Discovery Architecture - Visual Guide

## Complete System Architecture with Eureka

```
┌─────────────────────────────────────────────────────────────────────────┐
│                     Service Discovery Architecture                      │
└─────────────────────────────────────────────────────────────────────────┘

┌───────────────────────────────────────────────────────────────────────┐
│                         Eureka Server (:8761)                         │
│                        [Service Registry]                             │
│                                                                       │
│  Dashboard: http://localhost:8761                                    │
│  API: /eureka/apps                                                   │
│                                                                       │
│  Registered Services:                                                │
│  • api-gateway (1 instance)                                          │
│  • user-service (1 instance)                                         │
│  • media-service (1 instance)                                        │
│  • feed-service (1 instance)                                         │
│  • auth-service (1 instance)                                         │
└───────────────────────────────────────────────────────────────────────┘
                    ▲                    │
                    │                    │
        ┌───────────┴────────────┬───────┴──────────────┐
        │ Registration           │ Service Discovery    │
        │ & Heartbeat            │ (Fetch Registry)     │
        │                        │                      │
┌───────▼─────────┐      ┌──────▼──────┐      ┌───────▼────────┐
│  User Service   │      │   Media     │      │   Feed         │
│    :8081        │      │  Service    │      │  Service       │
│                 │      │   :8082     │      │   :8083        │
│ user-service    │      │media-service│      │ feed-service   │
└─────────────────┘      └─────────────┘      └────────────────┘
        ▲                        ▲                      ▲
        │                        │                      │
        └────────────────────────┴──────────────────────┘
                                 │
                    ┌────────────▼───────────┐
                    │   Auth Service :8084   │
                    │                        │
                    │    auth-service        │
                    └────────────────────────┘
                                 ▲
                                 │
                    ┌────────────┴────────────┐
                    │   API Gateway :8080     │
                    │                         │
                    │   api-gateway           │
                    │                         │
                    │  Routes:                │
                    │  /users/** → lb://user  │
                    │  /media/** → lb://media │
                    │  /feed/** → lb://feed   │
                    │  /api/auth/** → lb://auth│
                    └─────────────────────────┘
                                 ▲
                                 │
                        ┌────────┴────────┐
                        │   External      │
                        │   Clients       │
                        └─────────────────┘
```

## Service Registration Flow

```
┌──────────────┐
│  Service     │
│  Starts      │
└──────┬───────┘
       │
       ▼
┌──────────────────────────────────────┐
│ Read Configuration:                  │
│ • SPRING_APPLICATION_NAME            │
│ • EUREKA_CLIENT_SERVICEURL_DEFAULTZONE│
└──────┬───────────────────────────────┘
       │
       ▼
┌──────────────────────────────────────┐
│ Send Registration Request            │
│ POST /eureka/apps/{app-name}         │
│                                      │
│ Payload:                             │
│ {                                    │
│   "instance": {                      │
│     "hostName": "user-service",      │
│     "app": "USER-SERVICE",           │
│     "ipAddr": "172.18.0.5",          │
│     "status": "UP",                  │
│     "port": 8081,                    │
│     "healthCheckUrl": ".../health"   │
│   }                                  │
│ }                                    │
└──────┬───────────────────────────────┘
       │
       ▼
┌──────────────────────────────────────┐
│ Eureka Server                        │
│ • Stores instance info               │
│ • Adds to registry                   │
│ • Returns 204 No Content             │
└──────┬───────────────────────────────┘
       │
       ▼
┌──────────────────────────────────────┐
│ Service Sends Heartbeat              │
│ PUT /eureka/apps/{app}/{instance}    │
│                                      │
│ Every 30 seconds (default)           │
└──────┬───────────────────────────────┘
       │
       ▼
┌──────────────────────────────────────┐
│ Eureka Updates Last Heartbeat Time  │
│ • If no heartbeat for 90s → DOWN    │
│ • If DOWN for 3 min → Evicted       │
└──────────────────────────────────────┘
```

## Service Discovery Flow (API Gateway)

```
┌─────────────────┐
│  HTTP Request   │
│  GET /users/123 │
└────────┬────────┘
         │
         ▼
┌─────────────────────────────────────┐
│  API Gateway                        │
│  • Receives request                 │
│  • Matches route: /users/**         │
│  • Route URI: lb://user-service     │
└────────┬────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────┐
│  Fetch Service Registry from Eureka│
│  GET /eureka/apps/user-service      │
│                                     │
│  Response:                          │
│  {                                  │
│    "application": {                 │
│      "instance": [                  │
│        {                            │
│          "hostName": "user-service",│
│          "ipAddr": "172.18.0.5",    │
│          "port": 8081,              │
│          "status": "UP"             │
│        }                            │
│      ]                              │
│    }                                │
│  }                                  │
└────────┬────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────┐
│  Spring Cloud LoadBalancer          │
│  • Filters healthy instances        │
│  • Applies load balancing strategy  │
│  • Selects: 172.18.0.5:8081        │
└────────┬────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────┐
│  Forward Request                    │
│  GET http://172.18.0.5:8081/users/123│
└────────┬────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────┐
│  User Service                       │
│  • Processes request                │
│  • Returns response                 │
└────────┬────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────┐
│  Gateway Returns Response to Client │
└─────────────────────────────────────┘
```

## Load Balancing with Multiple Instances

```
┌────────────────────────────────────────────────────┐
│              Eureka Server Registry                │
│                                                    │
│  user-service:                                     │
│  • Instance 1: 172.18.0.5:8081 [UP]               │
│  • Instance 2: 172.18.0.6:8081 [UP]               │
│  • Instance 3: 172.18.0.7:8081 [UP]               │
└────────────────────────────────────────────────────┘
                      │
                      ▼
┌────────────────────────────────────────────────────┐
│           API Gateway (LoadBalancer)               │
│                                                    │
│  Strategy: Round Robin                             │
└────────────────────────────────────────────────────┘
       │              │               │
       │              │               │
   Request 1      Request 2       Request 3
       │              │               │
       ▼              ▼               ▼
┌──────────┐   ┌──────────┐   ┌──────────┐
│Instance 1│   │Instance 2│   │Instance 3│
│ :8081    │   │ :8081    │   │ :8081    │
└──────────┘   └──────────┘   └──────────┘
```

## Health Monitoring

```
┌───────────────────────────────────────┐
│         Eureka Server                 │
│                                       │
│  Health Check Process:                │
│  1. Expects heartbeat every 30s       │
│  2. If missed → wait 90s              │
│  3. Mark as DOWN                      │
│  4. If DOWN for 3 min → evict         │
└───────────────────────────────────────┘
        ▲           │
        │           │
    Heartbeat   Health Status
    (Every 30s) Update
        │           │
        │           ▼
┌───────────────────────────────────────┐
│       Service Instance                │
│                                       │
│  Health Check Endpoint:               │
│  GET /actuator/health                 │
│                                       │
│  Response:                            │
│  {                                    │
│    "status": "UP",                    │
│    "components": {                    │
│      "ping": {"status": "UP"},        │
│      "diskSpace": {"status": "UP"}    │
│    }                                  │
│  }                                    │
└───────────────────────────────────────┘
```

## Docker Network Architecture

```
┌─────────────────────────────────────────────────────┐
│          Docker Bridge Network                      │
│          (social-backend_default)                   │
│                                                     │
│  DNS: Container names resolve to IP addresses      │
│                                                     │
│  ┌──────────────┐    ┌──────────────┐             │
│  │ sb_eureka    │    │ sb_api       │             │
│  │ _server      │    │ _gateway     │             │
│  │ 172.18.0.2   │    │ 172.18.0.3   │             │
│  └──────────────┘    └──────────────┘             │
│                                                     │
│  ┌──────────────┐    ┌──────────────┐             │
│  │ sb_user      │    │ sb_media     │             │
│  │ _service     │    │ _service     │             │
│  │ 172.18.0.4   │    │ 172.18.0.5   │             │
│  └──────────────┘    └──────────────┘             │
│                                                     │
│  ┌──────────────┐    ┌──────────────┐             │
│  │ sb_feed      │    │ sb_auth      │             │
│  │ _service     │    │ _service     │             │
│  │ 172.18.0.6   │    │ 172.18.0.7   │             │
│  └──────────────┘    └──────────────┘             │
└─────────────────────────────────────────────────────┘
         │
         │ Port Mappings
         ▼
┌─────────────────────────────────────────────────────┐
│          Host Machine (localhost)                   │
│                                                     │
│  8761 → sb_eureka_server:8761                      │
│  8080 → sb_api_gateway:8080                        │
│  8081 → sb_user_service:8081                       │
│  8082 → sb_media_service:8082                      │
│  8083 → sb_feed_service:8083                       │
│  8084 → sb_auth_service:8084                       │
└─────────────────────────────────────────────────────┘
```

## Configuration Hierarchy

```
┌─────────────────────────────────────────────┐
│  docker-compose.yml                         │
│  (Environment Variables)                    │
│                                             │
│  SPRING_APPLICATION_NAME: user-service      │
│  EUREKA_CLIENT_SERVICEURL_DEFAULTZONE       │
│  EUREKA_CLIENT_ENABLED: true                │
│  EUREKA_INSTANCE_PREFER_IP_ADDRESS: true    │
└─────────────┬───────────────────────────────┘
              │ Overrides
              ▼
┌─────────────────────────────────────────────┐
│  application-docker.yml                     │
│  (Docker-specific configuration)            │
│                                             │
│  eureka:                                    │
│    client:                                  │
│      service-url:                           │
│        defaultZone: http://eureka-server... │
└─────────────┬───────────────────────────────┘
              │ Profile-based
              ▼
┌─────────────────────────────────────────────┐
│  application.yml                            │
│  (Default configuration)                    │
│                                             │
│  spring:                                    │
│    application:                             │
│      name: user-service                     │
└─────────────────────────────────────────────┘
```

## Timeline: Service Startup & Registration

```
Time  Event
─────────────────────────────────────────────────────────
0s    docker-compose up -d
      ├─ Start postgres, minio, redis
      └─ Start eureka-server

10s   Eureka Server UP
      └─ Dashboard available at :8761

15s   Start microservices
      ├─ user-service
      ├─ media-service
      ├─ feed-service
      └─ auth-service

20s   Services connecting to Eureka
      └─ Each sends registration request

25s   First registrations complete
      └─ Services visible in dashboard (status: STARTING)

30s   First heartbeat sent
      └─ Services marked as UP

35s   Start api-gateway
      └─ Gateway connects to Eureka

40s   Gateway registration complete
      └─ Gateway fetches service registry

45s   System fully operational
      ├─ All services: UP
      ├─ Gateway: Routing via Eureka
      └─ Load balancing: Active

60s   Second heartbeat cycle
      └─ All services healthy

90s   System stable
      └─ Ready for production traffic
```

## Quick Reference: Service Communication

### Direct Service-to-Service (Not Recommended)
```
user-service → http://media-service:8082/media/123
```

### Via API Gateway with Eureka (Recommended)
```
Client → Gateway → Eureka → Service
```

### Using RestTemplate with Load Balancer
```java
@LoadBalanced
@Bean
public RestTemplate restTemplate() {
    return new RestTemplate();
}

// Usage
restTemplate.getForObject("http://user-service/users/1", User.class);
//                        ↑ Service name from Eureka
```

### Using WebClient with Load Balancer
```java
webClient.get()
    .uri("http://user-service/users/1")
    .retrieve()
    .bodyToMono(User.class);
```

## Conclusion

This service discovery architecture provides:
- ✅ Dynamic service registration
- ✅ Automatic load balancing
- ✅ Health monitoring
- ✅ Fault tolerance
- ✅ Easy scalability
- ✅ Zero downtime deployments

