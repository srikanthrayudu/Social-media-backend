# 🚀 Quick Start Guide - Microservices Communication

## What Changed?

Your microservices now have **proper service-to-service communication** with:

✅ **Service Discovery** - All services register with Eureka  
✅ **Load Balancing** - Automatic distribution across instances  
✅ **Circuit Breakers** - Fault tolerance and graceful degradation  
✅ **Retry Logic** - Automatic retries on transient failures  
✅ **MongoDB Integration** - For messaging service  

---

## 🎯 Key Improvements

### 1. Service Discovery (Eureka)
- **Before**: Services used hardcoded URLs (http://localhost:8081)
- **After**: Services discover each other dynamically (http://user-service)
- **Benefit**: Works in any environment (local, Docker, Kubernetes)

### 2. Load Balancing
- **Before**: No load balancing, single instance only
- **After**: Client-side load balancing with Spring Cloud LoadBalancer
- **Benefit**: Can run multiple instances, automatic failover

### 3. Fault Tolerance
- **Before**: No circuit breakers, cascading failures possible
- **After**: Resilience4j circuit breakers and retries
- **Benefit**: Services degrade gracefully, fast failure, auto-recovery

---

## 🔧 How to Use

### Starting the System

```bash
# Start all services with Docker Compose
docker-compose up -d

# Check service status
docker-compose ps

# View logs
docker-compose logs -f
```

### Verify Service Discovery

```bash
# Check Eureka Dashboard
open http://localhost:8761

# Or use curl
curl http://localhost:8761/eureka/apps
```

### Test the Communication

```bash
# Run the comprehensive test script
./test-microservices-communication.sh

# Or test manually
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8081/actuator/health  # User Service
curl http://localhost:8083/api/feed/user/123?count=10  # Feed Service
```

---

## 📊 Service Architecture

```
┌─────────────────────────────────────────────────┐
│          Eureka Server (:8761)                  │
│         Service Registry                        │
└─────────────────┬───────────────────────────────┘
                  │
    ┌─────────────┼─────────────┬─────────────┐
    ↓             ↓             ↓             ↓
┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐
│  Auth    │  │  User    │  │  Media   │  │  Feed    │
│ Service  │  │ Service  │  │ Service  │  │ Service  │
│  :8084   │  │  :8081   │  │  :8082   │  │  :8083   │
└──────────┘  └────┬─────┘  └────┬─────┘  └────┬─────┘
                   │             │             │
                   ↓             ↓             ↓
              PostgreSQL    PostgreSQL    WebClient
                                          (LoadBalanced)
```

---

## 🔍 Service Communication Matrix

| Service | Calls | How | Features |
|---------|-------|-----|----------|
| Feed → User | `http://user-service` | WebClient + LoadBalancer | ✅ CB, ✅ Retry |
| Feed → Media | `http://media-service` | WebClient + LoadBalancer | ✅ CB, ✅ Retry |
| Feed → ML | `http://ml-model:5000` | WebClient (Direct) | ✅ CB, ✅ Retry |
| Gateway → All | Service Discovery | Spring Cloud Gateway | ✅ LB, ✅ Routes |

**Legend**: CB = Circuit Breaker, LB = Load Balancer

---

## 🧪 Testing Circuit Breakers

### Test Scenario 1: Service Failure
```bash
# Stop media service
docker-compose stop media-service

# Call feed service (should use fallback)
curl http://localhost:8083/api/feed/user/123?count=10

# Restart media service
docker-compose start media-service

# Circuit should auto-recover after wait duration
```

### Test Scenario 2: Load Balancing
```bash
# Scale user-service to 3 instances
docker-compose up -d --scale user-service=3

# Check Eureka - should see 3 instances
curl http://localhost:8761/eureka/apps/USER-SERVICE

# Requests will be distributed across all instances
```

---

## 📝 Configuration Files Changed

1. **docker-compose.yml** - Added MongoDB and messaging-service
2. **All service pom.xml** - Added LoadBalancer and Resilience4j dependencies
3. **All application.properties** - Added Eureka client configuration
4. **WebClientConfig.java** - Updated to use service discovery

---

## 🐛 Troubleshooting

### Service not registering with Eureka?
```bash
# Check service logs
docker-compose logs auth-service

# Verify Eureka is running
curl http://localhost:8761/actuator/health

# Check service configuration
docker exec -it auth-service env | grep EUREKA
```

### Circuit breaker always open?
```bash
# Check Resilience4j configuration
# Default: Opens after 50% failure rate in 10 requests
# Wait duration: 20-30 seconds before testing recovery

# View circuit breaker metrics
curl http://localhost:8083/actuator/metrics/resilience4j.circuitbreaker.state
```

### Load balancer not working?
```bash
# Verify @LoadBalanced annotation on WebClient.Builder
# Check if service name is correct (user-service not user_service)
# Ensure services are registered in Eureka
```

---

## 🎓 Understanding the Components

### Eureka Server
- **What**: Netflix service registry
- **Purpose**: Services register themselves and discover others
- **Port**: 8761
- **Dashboard**: http://localhost:8761

### Spring Cloud LoadBalancer
- **What**: Client-side load balancer
- **Purpose**: Distribute requests across multiple service instances
- **Algorithm**: Round-robin (default)

### Resilience4j
- **What**: Fault tolerance library
- **Components**:
  - Circuit Breaker: Prevents cascading failures
  - Retry: Automatic retry on transient failures
  - Rate Limiter: (Not yet configured)
  - Bulkhead: (Not yet configured)

---

## 📚 Next Steps

### Immediate
1. Run `./test-microservices-communication.sh`
2. Check Eureka dashboard
3. Review circuit breaker metrics

### Short-term
- [ ] Add distributed tracing (Zipkin/Jaeger)
- [ ] Implement API versioning
- [ ] Add correlation IDs
- [ ] Configure rate limiting

### Long-term
- [ ] Event-driven architecture (Kafka)
- [ ] Service mesh (Istio)
- [ ] GraphQL gateway
- [ ] Observability stack (Prometheus + Grafana)

---

## 💡 Best Practices

1. **Always use service names** (not hardcoded URLs)
2. **Configure circuit breakers** for external calls
3. **Add retry logic** with exponential backoff
4. **Monitor Eureka dashboard** regularly
5. **Use health checks** for all services
6. **Scale horizontally** when needed

---

## 🔗 Resources

- **Eureka Dashboard**: http://localhost:8761
- **API Gateway**: http://localhost:8080
- **Swagger UI**: http://localhost:8081/swagger-ui.html (each service)
- **Documentation**: See `MICROSERVICES_COMMUNICATION_IMPROVEMENTS.md`

---

## ✅ Checklist

After deployment, verify:

- [ ] All services show "UP" in Eureka
- [ ] Health checks return 200 OK
- [ ] Test script passes all tests
- [ ] Circuit breakers are configured
- [ ] MongoDB is connected (for messaging)
- [ ] MinIO is accessible (for media)
- [ ] Redis is connected (for caching)

---

**Need help?** Run `./test-microservices-communication.sh` for diagnostics.

**Questions?** Check `MICROSERVICES_COMMUNICATION_IMPROVEMENTS.md` for detailed information.

