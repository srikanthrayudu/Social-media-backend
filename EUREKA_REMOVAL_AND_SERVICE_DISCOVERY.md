# Eureka Removal and Service Discovery Configuration

**Date:** December 21, 2025  
**Status:** ✅ Complete - Eureka Fully Removed

## Overview

This document describes the complete removal of Netflix Eureka service discovery and the implementation of DNS-based service discovery suitable for Docker, Podman, and Kubernetes deployments.

## Changes Made

### 1. Removed Dependencies

#### From POMs (All Services)
- ❌ `spring-cloud-starter-netflix-eureka-client` - Already removed
- ❌ `spring-cloud-starter-loadbalancer` - Removed from:
  - `user-service/pom.xml`
  - `auth-service/pom.xml`
  - `feed-service/pom.xml`
  - `media-service/pom.xml`

#### From Java Code
- ❌ `@LoadBalanced` annotation - Removed from `user-service/.../RestTemplateConfig.java`
- ❌ `@EnableEurekaClient` / `@EnableDiscoveryClient` - Already removed from all Application classes

### 2. Updated Configuration Files

#### API Gateway
- **File:** `api-gateway/src/main/resources/application-docker.yml`
  - ❌ Removed Eureka client configuration section
  - ✅ Changed `lb://media-service` → `http://media-service:8082`
  - ✅ Changed `lb://feed-service` → `http://feed-service:8083`

#### Helm Charts
- **File:** `helm/social-backend/values.yaml`
  - ❌ Removed entire `eurekaServer` section

### 3. Enhanced RestTemplate/WebClient Configurations

#### user-service
- **File:** `user-service/.../RestTemplateConfig.java`
  - ✅ Removed `@LoadBalanced`
  - ✅ Added proper timeouts (5s connect, 10s read)
  - ✅ Uses `RestTemplateBuilder` for production-ready configuration

## Service-to-Service Communication Matrix

### Current Architecture

```
┌─────────────────┬──────────────────────┬─────────────────────────────────────┐
│ From Service    │ To Service           │ Environment Variable                │
├─────────────────┼──────────────────────┼─────────────────────────────────────┤
│ auth-service    │ user-service         │ SERVICES_USER_SERVICE_URL           │
│                 │                      │ Default: http://user-service:8081   │
├─────────────────┼──────────────────────┼─────────────────────────────────────┤
│ user-service    │ feed-service         │ FEED_SERVICE_URL                    │
│                 │                      │ Default: http://feed-service:8083   │
├─────────────────┼──────────────────────┼─────────────────────────────────────┤
│ media-service   │ user-service         │ USER_SERVICE_URL                    │
│                 │                      │ Default: http://user-service:8081   │
├─────────────────┼──────────────────────┼─────────────────────────────────────┤
│ feed-service    │ user-service         │ FEED_USER_BASE_URL                  │
│                 │                      │ Default: http://user-service:8081   │
├─────────────────┼──────────────────────┼─────────────────────────────────────┤
│ feed-service    │ media-service        │ FEED_MEDIA_BASE_URL                 │
│                 │                      │ Default: http://media-service:8082  │
├─────────────────┼──────────────────────┼─────────────────────────────────────┤
│ feed-service    │ ml-model (Python)    │ FEED_ML_BASE_URL                    │
│                 │                      │ Default: http://ml-model:5000       │
├─────────────────┼──────────────────────┼─────────────────────────────────────┤
│ messaging-svc   │ user-service         │ USER_SERVICE_URL                    │
│                 │                      │ Default: http://user-service:8081   │
└─────────────────┴──────────────────────┴─────────────────────────────────────┘
```

### API Gateway Routes

All routes use direct HTTP URLs with service names:

```yaml
- uri: http://auth-service:8084
- uri: http://user-service:8081
- uri: http://media-service:8082
- uri: http://feed-service:8083
- uri: http://messaging-service:8087
- uri: ws://messaging-service:8087  # WebSocket
```

## Service Discovery by Environment

### 1. Docker / Podman Compose

**Mechanism:** Docker/Podman DNS resolution
- Service names (e.g., `user-service`) resolve to container IPs automatically
- No additional configuration needed
- Round-robin load balancing for replicas via Docker Swarm (optional)

**Configuration:**
```yaml
# docker-compose.yml / podman-compose.yml
services:
  user-service:
    container_name: user-service
    networks:
      - social-network
  
  feed-service:
    environment:
      - FEED_USER_BASE_URL=http://user-service:8081
    networks:
      - social-network
```

### 2. Kubernetes

**Mechanism:** Kubernetes Service DNS
- Services are discoverable via `<service-name>.<namespace>.svc.cluster.local`
- Short form `<service-name>` works within the same namespace
- Built-in load balancing across pods
- No Eureka needed - Kubernetes handles everything

**Configuration:**
```yaml
# ConfigMap for service URLs (optional - can use defaults)
apiVersion: v1
kind: ConfigMap
metadata:
  name: service-urls
data:
  USER_SERVICE_URL: "http://user-service:8081"
  FEED_SERVICE_URL: "http://feed-service:8083"
  MEDIA_SERVICE_URL: "http://media-service:8082"
  ML_MODEL_URL: "http://ml-model:5000"
```

**Service Definition:**
```yaml
apiVersion: v1
kind: Service
metadata:
  name: user-service
spec:
  selector:
    app: user-service
  ports:
    - port: 8081
      targetPort: 8081
  type: ClusterIP  # Internal only
```

### 3. Local Development

**Mechanism:** Localhost with different ports
- Each service runs on a different port
- Use `http://localhost:<port>` for service URLs

**Configuration:**
```bash
# Local environment variables
export SERVICES_USER_SERVICE_URL=http://localhost:8081
export FEED_SERVICE_URL=http://localhost:8083
export FEED_USER_BASE_URL=http://localhost:8081
export FEED_MEDIA_BASE_URL=http://localhost:8082
export FEED_ML_BASE_URL=http://localhost:5000
```

## Resilience and Fault Tolerance

### Circuit Breakers
All services use **Resilience4j** for fault tolerance:
- Circuit breaker patterns on inter-service calls
- Retry logic with exponential backoff
- Timeout configurations in WebClient/RestTemplate

### Connection Timeouts

| Service       | Connect Timeout | Read Timeout |
|---------------|-----------------|--------------|
| user-service  | 5s              | 10s          |
| auth-service  | 3s              | 5s           |
| media-service | 3s              | 10s          |
| feed-service  | 2s              | 3-5s         |

### Load Balancing Strategy

#### Docker/Podman
- **Single Instance:** Direct connection to service
- **Multiple Instances:** Use Docker Swarm mode or nginx/HAProxy

#### Kubernetes
- **Built-in:** Kubernetes Service provides automatic load balancing
- **Algorithm:** Round-robin by default
- **Session Affinity:** Can be enabled via `sessionAffinity: ClientIP`

## Migration Benefits

### ✅ Advantages of Removing Eureka

1. **Simpler Architecture**
   - No need for separate service registry
   - Reduced infrastructure complexity
   - Fewer moving parts to maintain

2. **Better for Kubernetes**
   - Native Kubernetes service discovery
   - No duplicate service registry
   - Aligns with cloud-native patterns

3. **Reduced Resource Usage**
   - No Eureka server memory overhead (~512MB-1GB)
   - No additional network calls for service registration
   - Faster startup times

4. **Improved Reliability**
   - DNS is more reliable than custom service registry
   - No single point of failure (Eureka server)
   - Built-in to orchestration platform

5. **Production Ready**
   - Industry-standard approach
   - Well-tested and battle-proven
   - Easier for ops teams to understand

## Environment Variables Reference

### Complete List for All Services

#### API Gateway
```bash
REDIS_HOST=redis
REDIS_PORT=6379
JWT_SECRET=<your-secret>
```

#### Auth Service
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-auth:5432/authdb
SERVICES_USER_SERVICE_URL=http://user-service:8081
AUTH_JWT_SECRET=<your-secret>
AUTH_WEBHOOK_SECRET=<webhook-secret>
AUTH_WEBHOOK_TARGET_SERVICES=http://user-service:8081/internal/auth-events,http://media-service:8082/internal/auth-events,http://feed-service:8083/internal/auth-events
```

#### User Service
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-user:5432/userdb
FEED_SERVICE_URL=http://feed-service:8083
WEBHOOK_SECRET=<webhook-secret>
USER_SYNC_WEBHOOK_TARGETS=http://media-service:8082/internal/user-sync,http://messaging-service:8087/internal/user-sync,http://feed-service:8083/internal/user-sync
```

#### Media Service
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-media:5432/mediadb
USER_SERVICE_URL=http://user-service:8081
MEDIA_S3_ENDPOINT=http://minio:9000
SPRING_REDIS_HOST=redis
SPRING_RABBITMQ_HOST=rabbitmq
```

#### Feed Service
```bash
FEED_ML_BASE_URL=http://ml-model:5000
FEED_USER_BASE_URL=http://user-service:8081
FEED_MEDIA_BASE_URL=http://media-service:8082
WEBHOOK_SECRET=<webhook-secret>
```

#### Messaging Service
```bash
SPRING_DATA_MONGODB_URI=mongodb://mongodb:27017/messaging
SPRING_REDIS_HOST=redis
USER_SERVICE_URL=http://user-service:8081
WEBSOCKET_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173
```

## Kubernetes ConfigMap Example

```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: service-urls
  namespace: social-backend
data:
  # User Service
  USER_SERVICE_URL: "http://user-service:8081"
  SERVICES_USER_SERVICE_URL: "http://user-service:8081"
  FEED_USER_BASE_URL: "http://user-service:8081"
  
  # Feed Service
  FEED_SERVICE_URL: "http://feed-service:8083"
  
  # Media Service
  MEDIA_SERVICE_URL: "http://media-service:8082"
  FEED_MEDIA_BASE_URL: "http://media-service:8082"
  
  # ML Model
  FEED_ML_BASE_URL: "http://ml-model:5000"
  
  # Messaging Service
  MESSAGING_SERVICE_URL: "http://messaging-service:8087"
  
  # Infrastructure
  REDIS_HOST: "redis"
  REDIS_PORT: "6379"
  RABBITMQ_HOST: "rabbitmq"
  MINIO_ENDPOINT: "http://minio:9000"
```

## Health Check Verification

To verify services can communicate without Eureka:

```bash
# 1. Check all services are healthy
kubectl get pods -n social-backend

# 2. Test service DNS resolution
kubectl run -it --rm debug --image=curlimages/curl --restart=Never -- sh
# Inside pod:
curl http://user-service:8081/actuator/health
curl http://feed-service:8083/actuator/health
curl http://media-service:8082/actuator/health

# 3. Check service-to-service communication
kubectl logs -f deployment/feed-service | grep "user-service"
kubectl logs -f deployment/media-service | grep "user-service"
```

## Troubleshooting

### Issue: Service cannot connect to another service

**Diagnosis:**
```bash
# Check if service is running
kubectl get pods | grep <service-name>

# Check service endpoints
kubectl get endpoints <service-name>

# Check DNS resolution
kubectl exec -it <pod-name> -- nslookup <service-name>
```

**Solution:**
1. Verify service is running and healthy
2. Check service selector matches pod labels
3. Ensure both services are in the same network/namespace
4. Verify environment variables are set correctly

### Issue: Timeout connecting to service

**Diagnosis:**
```bash
# Check network policies
kubectl get networkpolicies

# Check service logs
kubectl logs <pod-name>
```

**Solution:**
1. Increase timeout values in WebClient/RestTemplate
2. Check circuit breaker settings
3. Verify no network policies blocking traffic
4. Check resource limits aren't causing slowdowns

## Next Steps

### For Production Deployment

1. **Configure Resource Limits**
   - Set appropriate CPU/Memory limits in Kubernetes
   - Configure HPA (Horizontal Pod Autoscaler) based on load

2. **Add Monitoring**
   - Enable Prometheus metrics on all services
   - Set up Grafana dashboards for service mesh visualization
   - Configure alerts for service communication failures

3. **Implement Service Mesh (Optional)**
   - Consider Istio or Linkerd for advanced traffic management
   - Provides mTLS, advanced routing, observability
   - Only if needed - adds complexity

4. **DNS Caching**
   - Configure DNS caching in Kubernetes (CoreDNS)
   - Reduces DNS lookup latency
   - Improves resilience

## References

- [Spring Cloud Gateway Documentation](https://spring.io/projects/spring-cloud-gateway)
- [Kubernetes Service Discovery](https://kubernetes.io/docs/concepts/services-networking/service/)
- [Resilience4j Documentation](https://resilience4j.readme.io/)
- [Docker Networking](https://docs.docker.com/network/)

---

**Last Updated:** December 21, 2025  
**Maintained By:** Platform Team

