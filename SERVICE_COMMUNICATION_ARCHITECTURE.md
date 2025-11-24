# Service Communication Architecture - Complete Overview

## 📊 Communication Patterns Summary

This document provides a comprehensive view of how services communicate in the social media platform.

**Last Updated:** November 25, 2025

---

## 🔄 Communication Types

### 1. Synchronous REST (WebClient)
**Used For:** Real-time data fetching, request-response patterns

### 2. Webhooks (Async HTTP)
**Used For:** Event notifications, state changes

### 3. Service Discovery (Eureka)
**Used For:** Dynamic service location, load balancing

---

## 🗺️ Complete Communication Map

```
┌─────────────────────────────────────────────────────────────────────────┐
│                              API Gateway :8080                           │
│                          (Entry point for all requests)                  │
└────────────┬────────────────────────────────────────────────────────────┘
             │
             ├─────────────────┬────────────────┬─────────────┬────────────┐
             │                 │                │             │            │
             ↓                 ↓                ↓             ↓            ↓
    ┌─────────────┐   ┌─────────────┐  ┌─────────────┐  ┌──────────┐  ┌──────┐
    │    Auth     │   │    User     │  │    Media    │  │   Feed   │  │ Msg  │
    │  Service    │   │  Service    │  │  Service    │  │ Service  │  │  Svc │
    │   :8084     │   │   :8081     │  │   :8082     │  │  :8083   │  │:8085 │
    └─────────────┘   └──────┬──────┘  └─────────────┘  └────┬─────┘  └──────┘
                             │                                │
                             │                                │
                             │ ┌─────────── WEBHOOKS ──────┐ │
                             │ │                            │ │
                             ↓ ↓                            ↓ ↓
                      ┌──────────────────────────────────────────────┐
                      │  Category Weights Update (Async)             │
                      │  • Event: user.category_weights.updated       │
                      │  • Method: POST /webhooks/users/{id}/categories│
                      │  • Security: HMAC-SHA256 Signature           │
                      │  • Retries: 3 attempts with backoff          │
                      └──────────────────────────────────────────────┘
                             │
                             ↓
                      ┌──────────────────────────────────────────────┐
                      │         SYNCHRONOUS REST (WebClient)         │
                      └──────────────────────────────────────────────┘
                             │
          ┌──────────────────┼──────────────────┬──────────────────┐
          │                  │                  │                  │
          ↓                  ↓                  ↓                  ↓
    ┌──────────┐      ┌──────────┐      ┌──────────┐      ┌──────────┐
    │   User   │      │  Media   │      │    ML    │      │  Eureka  │
    │ Service  │      │ Service  │      │  Model   │      │  Server  │
    │          │      │          │      │  :5000   │      │  :8761   │
    └──────────┘      └──────────┘      └──────────┘      └──────────┘
         ↑                  ↑                  ↑
         │                  │                  │
         └──────────────────┴──────────────────┘
                 Feed Service Calls:
                 • Get User Preferences
                 • Fetch Candidate Reels
                 • Rank Reels with AI
```

---

## 📡 Feed Service Communication Matrix

| Target Service | Protocol | Method | Load Balanced | Circuit Breaker | Retry | Timeout | Fallback | Purpose |
|----------------|----------|--------|---------------|-----------------|-------|---------|----------|---------|
| **user-service** | REST (WebClient) | GET | ✅ Yes (Eureka) | ✅ Yes | ✅ 2x | 3s | Empty map | Fetch user preferences |
| **media-service** | REST (WebClient) | GET | ✅ Yes (Eureka) | ✅ Yes | ✅ 2x | 4s | Mock reels | Fetch candidate reels |
| **ml-model** | REST (WebClient) | POST | ❌ Direct URL | ✅ Yes | ✅ 3x | 5s | Java scoring | AI ranking |
| **user-service** | Webhook (Receive) | POST | N/A | N/A | N/A | N/A | N/A | Receive category updates |

---

## 📡 User Service Communication Matrix

| Target Service | Protocol | Method | Load Balanced | Circuit Breaker | Retry | Purpose |
|----------------|----------|--------|---------------|-----------------|-------|---------|
| **feed-service** | Webhook (Send) | POST | ❌ Direct URL | ❌ No | ✅ 3x | Notify category changes |

---

## 🔄 Data Flow Examples

### Example 1: Get Personalized Feed (Detailed)

```
Client
  ↓ GET /feed?userId=123&count=20
API Gateway :8080
  ↓ Route to feed-service
Feed Service :8083
  ↓
  ├─→ [1A] GET media-service:8082/media/reels?category=Tech&size=100
  │     ← 100 tech reels with interaction stats
  │
  ├─→ [1B] GET media-service:8082/media/reels?category=Music&size=100
  │     ← 100 music reels with interaction stats
  │
  ├─→ [1C] GET media-service:8082/media/reels?category=Sports&size=100
  │     ← 100 sports reels with interaction stats
  │
  ├─→ [1D] GET media-service:8082/media/reels?category=Gaming&size=100
  │     ← 100 gaming reels with interaction stats
  │
  ├─→ [1E] GET media-service:8082/media/reels?category=Comedy&size=100
  │     ← 100 comedy reels with interaction stats
  │
  ├─→ [1F] GET media-service:8082/media/reels?category=News&size=100
  │     ← 100 news reels with interaction stats
  │     
  │   Total candidates: 600 reels (6 categories × 100 each)
  │
  ├─→ [2] GET user-service:8081/users/123/categories
  │     ← Category weights: {Tech: 0.9, Music: 0.6, Sports: 0.3, ...}
  │
  ├─→ [3] Split into category boxes (in-memory)
  │     Tech Box: 100 reels + BoxParams(wViews=0.3, wLikes=0.4, ...)
  │     Music Box: 100 reels + BoxParams
  │     Sports Box: 100 reels + BoxParams
  │     Gaming Box: 100 reels + BoxParams
  │     Comedy Box: 100 reels + BoxParams
  │     News Box: 100 reels + BoxParams
  │
  ├─→ [4A] POST ml-model:5000/rank
  │     Request: {reels: [100 Tech reels], boxParams: {...}}
  │     ← Ranked tech reels (sorted by ML score)
  │
  ├─→ [4B] POST ml-model:5000/rank
  │     Request: {reels: [100 Music reels], boxParams: {...}}
  │     ← Ranked music reels (sorted by ML score)
  │
  ├─→ [4C-4F] POST ml-model:5000/rank (4 more categories)
  │     ← Ranked reels for Gaming, Comedy, Sports, News
  │
  └─→ [5] Weighted merge based on user preferences
       Tech: 9 reels (45% - highest weight 0.9)
       Music: 6 reels (30% - medium weight 0.6)
       Gaming: 3 reels (15%)
       Comedy: 1 reel (5%)
       Sports: 1 reel (5%)
       News: 0 reels (lowest weight)
       ↓
Client ← Personalized feed (20 reels from 600 candidates)
```

**Timeline:**
- Step 1A-1F: ~250ms (6 parallel media calls, 100 reels each)
- Step 2: ~100ms (user category weights, cached)
- Step 3: ~5ms (in-memory splitting)
- Step 4A-4F: ~400ms (6 parallel ML ranking calls, 100 reels each)
- Step 5: ~30ms (weighted merge from larger pool)
- **Total: ~785ms**

**Benefits of 100 reels per category:**
- Better variety and diversity in final feed
- More accurate ML ranking with larger dataset
- Higher quality personalization
- Better handling of user preferences

**With Fallbacks:**
- If media-service down: Use mock reels (~550ms total)
- If ml-model down: Use Java scoring (~525ms total)
- If both down: Mock reels + Java scoring (~550ms total)

### Example 2: Update User Category Weights (Webhook)

```
Client
  ↓ PUT /users/123/preferences
API Gateway :8080
  ↓ Route to user-service
User Service :8081
  ↓
  ├─→ [1] Update PostgreSQL database
  │     UPDATE user_preferences SET category_weights = ...
  │     ← Success
  │
  ├─→ [2] Return response to client (FAST - don't wait for webhook)
  │     ↓
  │   Client ← 200 OK (response time: ~150ms)
  │
  └─→ [3] Async webhook trigger (background thread)
       ↓
       WebhookService.sendToFeedService()
       ↓
       POST feed-service:8083/webhooks/users/123/categories
       Headers:
         X-Webhook-Event: user.category_weights.updated
         X-Webhook-Signature: <HMAC-SHA256>
       Body:
         {categoryWeights: {Tech: 0.9}, replace: true}
       ↓
     Feed Service :8083
       ↓
       Validate HMAC signature
       ↓
       CategoryWeightsStore.replace(123, weights)
       ↓
       200 OK
```

**Timeline:**
- Step 1: ~100ms (DB update)
- Step 2: Client receives response (~150ms total)
- Step 3: Webhook delivery (~200ms, async - doesn't block client)

**Key Benefit:** Client gets response in 150ms instead of 350ms

---

## 🔒 Security Comparison

### Synchronous REST (WebClient)

```
Feed Service → User Service
├─ Authentication: Service-to-service trust (internal network)
├─ Authorization: None (trusted services)
└─ Transport: HTTP (Docker internal network)
```

### Webhooks

```
User Service → Feed Service
├─ Authentication: HMAC-SHA256 signature
│   Algorithm: Base64(HMAC-SHA256(eventId.timestamp.eventType, secret))
├─ Authorization: Signature validation
├─ Transport: HTTP with signed headers
└─ Headers:
    X-Webhook-Signature: <signature>
    X-Webhook-ID: <uuid>
    X-Webhook-Timestamp: <iso-8601>
    X-Webhook-Event: <event-type>
```

**Why Webhooks Need Security:**
- Can be called from outside the service mesh
- May be exposed through API gateway
- Prevent replay attacks
- Ensure message integrity

---

## ⚙️ Configuration Quick Reference

### User Service Environment Variables

```bash
# Service discovery
EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-server:8761/eureka/

# Webhook configuration
FEED_SERVICE_URL=http://feed-service:8083
WEBHOOK_SECRET=production-webhook-secret-2025
WEBHOOK_ENABLED=true
```

### Feed Service Environment Variables

```bash
# Service discovery
EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-server:8761/eureka/

# Service URLs (used by WebClient with load balancing)
FEED_USER_BASE_URL=http://user-service:8081  # Via Eureka
FEED_MEDIA_BASE_URL=http://media-service:8082 # Via Eureka
FEED_ML_BASE_URL=http://ml-model:5000         # Direct URL

# Webhook configuration
WEBHOOK_SECRET=production-webhook-secret-2025
WEBHOOK_VALIDATION_ENABLED=true
```

---

## 🔧 Resilience Patterns

### Circuit Breaker Settings

| Service | Failure Threshold | Wait Duration | Sliding Window |
|---------|------------------|---------------|----------------|
| user-service | 50% | 20s | 10 requests |
| media-service | 50% | 20s | 10 requests |
| ml-model | 50% | 30s | 10 requests |

### Retry Policies

| Service | Max Attempts | Wait Duration | Strategy |
|---------|-------------|---------------|----------|
| user-service | 2 | 300ms | Fixed delay |
| media-service | 2 | 300ms | Fixed delay |
| ml-model | 3 | 500ms | Fixed delay |
| webhooks | 3 | 1s, 2s, 4s | Exponential backoff |

### Timeouts

| Service | Connection | Read | Write |
|---------|-----------|------|-------|
| user-service | 2s | 3s | 3s |
| media-service | 2s | 4s | 4s |
| ml-model | 2s | 5s | 5s |

---

## 📊 When to Use Each Pattern

### Use Synchronous REST When:
- ✅ Need immediate response
- ✅ Request-response pattern
- ✅ Data needed to complete operation
- ✅ Strong consistency required

**Examples:**
- Fetching user preferences for feed generation
- Getting reel metadata
- ML model ranking

### Use Webhooks When:
- ✅ Fire-and-forget notifications
- ✅ Event-driven architecture
- ✅ Don't need immediate response
- ✅ Can tolerate eventual consistency

**Examples:**
- User preference updates
- Profile changes
- User deletion notifications

### Use Message Queue When:
- ✅ Need guaranteed delivery
- ✅ Message persistence required
- ✅ Complex workflows with multiple consumers
- ✅ Ordering is critical

**Examples:**
- Payment processing
- Order fulfillment
- Email notifications (future)

---

## 🚀 Performance Comparison

### Feed Generation Performance

**Without Webhooks (Old Approach):**
```
User updates preferences
  ↓ Update DB (100ms)
  ↓ Sync call to feed-service (200ms)
  ↓ Return to client
Total: 300ms
```

**With Webhooks (New Approach):**
```
User updates preferences
  ↓ Update DB (100ms)
  ↓ Queue webhook (async, ~5ms)
  ↓ Return to client
Total: 105ms (65% faster!)

Background:
  ↓ Webhook delivery (200ms, async)
```

### Feed Service Response Time

| Scenario | Sync Only | With Webhooks |
|----------|-----------|---------------|
| User preferences cached | 500ms | 500ms |
| User preferences NOT cached | 800ms | 500ms |
| **Improvement** | - | **37% faster** |

---

## 📈 Monitoring & Observability

### Key Metrics to Track

#### REST Calls
- Request rate (requests/sec)
- Response time (p50, p95, p99)
- Error rate (%)
- Circuit breaker state changes
- Retry attempts

#### Webhooks
- Delivery success rate (%)
- Delivery latency (ms)
- Retry rate (%)
- Signature validation failures
- Queue depth

#### Service Discovery
- Service registration count
- Health check failures
- Service instance changes

---

## 🔍 Troubleshooting Guide

### Webhook Not Received

```bash
# 1. Check if webhook was sent
docker-compose logs user-service | grep "Webhook queued"

# 2. Check webhook delivery status
docker-compose logs user-service | grep "Webhook delivered"

# 3. Check feed-service received it
docker-compose logs feed-service | grep "Webhook processed"

# 4. Check signature validation
docker-compose logs feed-service | grep "signature"
```

### REST Call Failing

```bash
# 1. Check service health
curl http://localhost:8083/actuator/health

# 2. Check Eureka registration
curl http://localhost:8761/eureka/apps

# 3. Check circuit breaker state
docker-compose logs feed-service | grep "CircuitBreaker"

# 4. Check network connectivity
docker-compose exec feed-service ping user-service
```

---

## 📚 Related Documentation

- [WEBHOOK_COMMUNICATION_GUIDE.md](./WEBHOOK_COMMUNICATION_GUIDE.md) - Detailed webhook implementation
- [MICROSERVICES_COMMUNICATION_IMPROVEMENTS.md](./MICROSERVICES_COMMUNICATION_IMPROVEMENTS.md) - REST communication
- [ARCHITECTURE.md](./ARCHITECTURE.md) - Overall system architecture

---

**Status:** ✅ Production Ready  
**Last Updated:** November 25, 2025

