# API Gateway Routing Architecture Diagram

## 🎯 Overview

This document provides a visual representation of how requests flow from clients through the API Gateway to microservices.

---

## 📊 High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                          CLIENT APPLICATIONS                         │
│  (Frontend, Mobile Apps, Third-party Integrations, Postman, etc.)  │
└────────────────────────────┬────────────────────────────────────────┘
                             │
                             │ HTTP/HTTPS Requests
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────────┐
│                          API GATEWAY                                 │
│                      (Port: 8080)                                    │
│                                                                      │
│  ┌────────────────────────────────────────────────────────────┐   │
│  │ Features:                                                    │   │
│  │  • Load Balancing (Eureka-based)                           │   │
│  │  • JWT Authentication                                       │   │
│  │  • Rate Limiting (Redis-based)                             │   │
│  │  • Circuit Breaker (Resilience4j)                          │   │
│  │  • Request Routing                                          │   │
│  │  • CORS Handling                                            │   │
│  └────────────────────────────────────────────────────────────┘   │
└───────┬────────┬──────────┬──────────┬───────────┬────────┬────────┘
        │        │          │          │           │        │
        │        │          │          │           │        │
        ▼        ▼          ▼          ▼           ▼        ▼
┌───────────┐ ┌──────┐  ┌───────┐  ┌──────┐  ┌────────┐ ┌──────────┐
│   Auth    │ │ User │  │ Media │  │ Feed │  │Messaging│ │  Eureka  │
│  Service  │ │Service│  │Service│  │Service│  │ Service│ │  Server  │
│           │ │      │  │       │  │      │  │        │ │          │
│  :8084    │ │ :8081│  │ :8082 │  │ :8083│  │  :8087 │ │  :8761   │
└─────┬─────┘ └──┬───┘  └───┬───┘  └──┬───┘  └────┬───┘ └──────────┘
      │          │          │          │           │
      │          │          │          │           │
      ▼          ▼          ▼          ▼           ▼
┌──────────────────────────────────────────────────────────────────┐
│                      INFRASTRUCTURE LAYER                         │
│                                                                   │
│  ┌──────────┐  ┌──────────┐  ┌───────┐  ┌──────┐  ┌──────────┐│
│  │PostgreSQL│  │PostgreSQL│  │MongoDB│  │ Redis│  │  MinIO   ││
│  │  Auth    │  │  Media   │  │Messaging│  │Cache │  │ Storage  ││
│  │   DB     │  │   DB     │  │   DB   │  │      │  │          ││
│  │  :5432   │  │  :5433   │  │ :27017 │  │ :6379│  │  :9000   ││
│  └──────────┘  └──────────┘  └───────┘  └──────┘  └──────────┘│
│                                                                   │
│  ┌──────────┐  ┌──────────┐                                     │
│  │PostgreSQL│  │ RabbitMQ │                                     │
│  │  User    │  │ Message  │                                     │
│  │   DB     │  │  Queue   │                                     │
│  │  :5434   │  │  :5672   │                                     │
│  └──────────┘  └──────────┘                                     │
└───────────────────────────────────────────────────────────────────┘
```

---

## 🔀 Detailed Request Flow

### Example: User Login Flow

```
┌─────────┐
│ Client  │
└────┬────┘
     │
     │ POST /api/auth/login
     │ { email, password }
     ▼
┌──────────────────┐
│   API Gateway    │
│     :8080        │
├──────────────────┤
│ 1. Receive POST  │
│ 2. Match route   │──────► Route: /api/auth/**
│ 3. No StripPrefix│          URI: lb://auth-service
│ 4. Forward to    │          No JWT check (public endpoint)
│    auth-service  │
└────┬─────────────┘
     │
     │ POST /api/auth/login
     │ (forwarded as-is)
     ▼
┌──────────────────┐
│  Auth Service    │
│     :8084        │
├──────────────────┤
│ 1. Validate creds│
│ 2. Generate JWT  │
│ 3. Return token  │
└────┬─────────────┘
     │
     │ { token, refreshToken, user }
     ▼
┌──────────────────┐
│   API Gateway    │
│ (Pass through)   │
└────┬─────────────┘
     │
     │ Response
     ▼
┌─────────┐
│ Client  │
│ (Stores │
│  token) │
└─────────┘
```

---

## 🔀 Authenticated Request Flow

### Example: Get User Profile

```
┌─────────┐
│ Client  │
└────┬────┘
     │
     │ GET /api/v1/profiles/123
     │ Authorization: Bearer <JWT>
     ▼
┌──────────────────────────────┐
│       API Gateway            │
│         :8080                │
├──────────────────────────────┤
│ 1. Receive GET request       │
│ 2. Extract JWT from header   │
│ 3. Validate JWT signature    │──────► JWT Secret: shared-secret-key
│ 4. Verify expiration         │
│ 5. Match route pattern       │──────► Route: /api/v1/profiles/**
│ 6. Apply StripPrefix=1       │          URI: lb://user-service
│ 7. Query Eureka for service  │          Remove '/api' prefix
│ 8. Load balance if multiple  │
│ 9. Forward request           │
└────┬─────────────────────────┘
     │
     │ GET /v1/profiles/123
     │ Authorization: Bearer <JWT>
     │ (prefix stripped)
     ▼
┌──────────────────────────────┐
│      User Service            │
│         :8081                │
├──────────────────────────────┤
│ 1. Receive request           │
│ 2. Validate JWT (optional)   │
│ 3. Route to ProfileController│──────► @RequestMapping("/v1/profiles")
│ 4. Execute business logic    │
│ 5. Query database            │
│ 6. Return profile data       │
└────┬─────────────────────────┘
     │
     │ { userId: 123, username: "...", ... }
     ▼
┌──────────────────────────────┐
│       API Gateway            │
│    (Pass through response)   │
└────┬─────────────────────────┘
     │
     │ Response
     ▼
┌─────────┐
│ Client  │
└─────────┘
```

---

## 🗺️ Complete Route Mapping

### Auth Service (No Prefix Stripping)

```
External Request              Gateway Route              Service Endpoint
─────────────────            ───────────────            ────────────────
/api/auth/register    ─────► lb://auth-service   ─────► /api/auth/register
/api/auth/login       ─────► lb://auth-service   ─────► /api/auth/login
/api/auth/logout      ─────► lb://auth-service   ─────► /api/auth/logout
/api/webauthn/**      ─────► lb://auth-service   ─────► /api/webauthn/**

StripPrefix: 0 (passes path as-is)
```

### User Service (Strip /api prefix)

```
External Request                      Gateway Route            Service Endpoint
─────────────────                    ───────────────          ────────────────
/api/v1/users                  ─────► lb://user-service ─────► /v1/users
/api/v1/users/123              ─────► lb://user-service ─────► /v1/users/123
/api/v1/users/123/settings     ─────► lb://user-service ─────► /v1/users/123/settings
/api/v1/users/123/preferences  ─────► lb://user-service ─────► /v1/users/123/preferences
/api/v1/users/123/priority     ─────► lb://user-service ─────► /v1/users/123/priority
/api/v1/profiles/123           ─────► lb://user-service ─────► /v1/profiles/123
/api/v1/accounts/123           ─────► lb://user-service ─────► /v1/accounts/123

StripPrefix: 1 (removes /api)
```

### Media Service (Strip /api prefix)

```
External Request                      Gateway Route            Service Endpoint
─────────────────                    ───────────────          ────────────────
/api/v1/media/reels/upload     ─────► lb://media-service ─────► /v1/media/reels/upload
/api/v1/media/reels/123        ─────► lb://media-service ─────► /v1/media/reels/123
/api/v1/media/posts/text       ─────► lb://media-service ─────► /v1/media/posts/text
/api/v1/media/posts/456        ─────► lb://media-service ─────► /v1/media/posts/456

StripPrefix: 1 (removes /api)
Timeout: 60000ms (for large file uploads)
```

### Feed Service (Strip /api prefix)

```
External Request                      Gateway Route            Service Endpoint
─────────────────                    ───────────────          ────────────────
/api/v1/feed/123               ─────► lb://feed-service ─────► /v1/feed/123
/api/v1/feed/123/interactions  ─────► lb://feed-service ─────► /v1/feed/123/interactions
/api/v1/feed/123/weights       ─────► lb://feed-service ─────► /v1/feed/123/weights

StripPrefix: 1 (removes /api)
```

### Messaging Service (Strip /api prefix + WebSocket)

```
HTTP API:
External Request                           Gateway Route              Service Endpoint
─────────────────                         ───────────────            ────────────────
/api/v1/conversations              ─────► lb://messaging-service ─────► /v1/conversations
/api/v1/conversations/123          ─────► lb://messaging-service ─────► /v1/conversations/123
/api/v1/conversations/123/messages ─────► lb://messaging-service ─────► /v1/conversations/123/messages

StripPrefix: 1 (removes /api)

WebSocket:
External Request                           Gateway Route              Service Endpoint
─────────────────                         ───────────────            ────────────────
/ws/**                             ─────► lb:ws://messaging-service ─────► /ws/**

StripPrefix: 0 (passes path as-is)
Timeout: 300000ms (5 minutes for WebSocket)
```

---

## 🔒 Security Flow

```
┌──────────────────────────────────────────────────────────────────┐
│                        Security Layer                             │
└──────────────────────────────────────────────────────────────────┘

┌─────────┐                                           ┌──────────┐
│ Client  │                                           │  Auth    │
│         │                                           │ Service  │
└────┬────┘                                           └────┬─────┘
     │                                                      │
     │ 1. Login Request                                    │
     │ ──────────────────────────────────────────────────► │
     │                                                      │
     │ 2. Validate Credentials                             │
     │                                                      │
     │ 3. Generate JWT Token                               │
     │    (signed with shared secret)                      │
     │                                                      │
     │ 4. Return JWT                                       │
     │ ◄────────────────────────────────────────────────── │
     │                                                      │
     │                                                      │
┌────▼────┐                                           ┌──────────┐
│ Client  │                                           │   API    │
│ (stores │                                           │ Gateway  │
│  JWT)   │                                           └────┬─────┘
└────┬────┘                                                │
     │                                                     │
     │ 5. Subsequent Request + JWT in Header              │
     │ ──────────────────────────────────────────────────► │
     │                                                      │
     │ 6. Validate JWT Signature                           │
     │    (using same shared secret)                       │
     │                                                      │
     │ 7. Check Expiration                                 │
     │                                                      │
     │ 8. Extract User Info from Claims                    │
     │                                                      │
     │ 9. Forward to Service (with JWT)                    │
     │                                        ┌──────────┐ │
     │                                        │  User    │ │
     │                                        │ Service  │ │
     │                                        └────┬─────┘ │
     │                                             │       │
     │                                             │◄──────┘
     │                                             │
     │ 10. Service can optionally re-validate JWT │
     │     (but trusts gateway)                    │
     │                                             │
     │ 11. Return Response                         │
     │ ◄───────────────────────────────────────────┘
     │
     ▼
```

**Shared JWT Secret:**
```
a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ
```

**Configured In:**
- api-gateway: `security.jwt.secret`
- auth-service: `auth.jwt.secret`
- user-service: `auth.jwt.secret`
- media-service: `auth.jwt.secret`
- feed-service: `auth.jwt.secret`
- messaging-service: `auth.jwt.secret`

---

## 🔄 Load Balancing with Eureka

```
┌───────────────────────────────────────────────────────────────┐
│                    Eureka Server (:8761)                       │
│                                                                │
│  Service Registry:                                             │
│  ┌──────────────────────────────────────────────────────┐    │
│  │ user-service:                                        │    │
│  │   - instance-1: 172.18.0.5:8081 (UP)               │    │
│  │   - instance-2: 172.18.0.6:8081 (UP)               │    │
│  │                                                      │    │
│  │ media-service:                                       │    │
│  │   - instance-1: 172.18.0.7:8082 (UP)               │    │
│  │                                                      │    │
│  │ feed-service:                                        │    │
│  │   - instance-1: 172.18.0.8:8083 (UP)               │    │
│  │                                                      │    │
│  │ messaging-service:                                   │    │
│  │   - instance-1: 172.18.0.9:8087 (UP)               │    │
│  └──────────────────────────────────────────────────────┘    │
└───────────────────────────────────────────────────────────────┘
                             ▲
                             │
                             │ Fetch Registry
                             │ Every 30s
                             │
┌───────────────────────────┴────────────────────────────────────┐
│                    API Gateway (:8080)                          │
│                                                                 │
│  Load Balancing Strategy: Round Robin                          │
│                                                                 │
│  Request 1: /api/v1/users/123                                 │
│     ──────► lb://user-service ──────► instance-1 (172.18.0.5) │
│                                                                 │
│  Request 2: /api/v1/users/456                                 │
│     ──────► lb://user-service ──────► instance-2 (172.18.0.6) │
│                                                                 │
│  Request 3: /api/v1/users/789                                 │
│     ──────► lb://user-service ──────► instance-1 (172.18.0.5) │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🎯 Route Priority & Matching Order

**Critical:** Spring Cloud Gateway matches routes in the ORDER they are defined.

```yaml
# ✅ CORRECT ORDER (Specific to General)

1. /api/v1/users/{userId}/settings/**     # Most specific
2. /api/v1/users/{userId}/preferences/**  # Specific
3. /api/v1/users/{userId}/priority/**     # Specific
4. /api/v1/users/**                       # General (catches remaining)

# ❌ WRONG ORDER (Would cause issues)

1. /api/v1/users/**                       # Would match ALL user paths
2. /api/v1/users/{userId}/settings/**     # NEVER REACHED!
3. /api/v1/users/{userId}/preferences/**  # NEVER REACHED!
```

**Example Flow:**
```
Request: GET /api/v1/users/123/settings/privacy

1. Check route 1: /api/v1/users/{userId}/settings/** → ✅ MATCH!
2. Forward to user-service
3. (Don't check remaining routes)

Request: GET /api/v1/users/123

1. Check route 1: /api/v1/users/{userId}/settings/** → ❌ No match
2. Check route 2: /api/v1/users/{userId}/preferences/** → ❌ No match
3. Check route 3: /api/v1/users/{userId}/priority/** → ❌ No match
4. Check route 4: /api/v1/users/** → ✅ MATCH!
5. Forward to user-service
```

---

## 📊 Port Allocation

| Service | Internal Port | External Port | Database Port |
|---------|---------------|---------------|---------------|
| Eureka Server | 8761 | 8761 | - |
| API Gateway | 8080 | 8080 | - |
| Auth Service | 8084 | 8084 | 5432 (PostgreSQL) |
| User Service | 8081 | 8081 | 5434 (PostgreSQL) |
| Media Service | 8082 | 8082 | 5433 (PostgreSQL) |
| Feed Service | 8083 | 8083 | - |
| Messaging Service | 8087 | 8087 | 27017 (MongoDB) |
| ML Model | 5000 | 5000 | - |
| Redis | 6379 | 6379 | - |
| MinIO | 9000 | 9000/9001 | - |
| RabbitMQ | 5672 | 5672/15672 | - |

---

## 🚀 Performance Optimization

### 1. Connection Pooling

```yaml
# API Gateway Configuration
spring:
  cloud:
    gateway:
      httpclient:
        pool:
          type: ELASTIC
          max-connections: 500
          max-pending-acquires: 1000
```

### 2. Timeouts

| Service Type | Connect Timeout | Response Timeout | Reason |
|--------------|-----------------|------------------|--------|
| Auth | 5s | 10s | Fast authentication |
| User | 5s | 15s | Database queries |
| Media | 10s | 60s | Large file uploads |
| Feed | 5s | 15s | ML ranking calls |
| Messaging | 5s | 10s | Quick messaging |
| WebSocket | - | 300s | Long-lived connection |

### 3. Circuit Breaker

```
Normal State:
┌────────┐         ┌─────────┐
│Gateway │────────►│ Service │ (Healthy)
└────────┘         └─────────┘

Failure Detection (50% error rate):
┌────────┐    X    ┌─────────┐
│Gateway │────────►│ Service │ (Failing)
└────────┘         └─────────┘
     │
     └─────► Open Circuit

Circuit Open (30s):
┌────────┐         ┌─────────┐
│Gateway │   X     │ Service │ (Not called)
└────────┘         └─────────┘
     │
     └─────► Return fallback/error

Half-Open State (Test):
┌────────┐    ?    ┌─────────┐
│Gateway │────────►│ Service │ (Testing)
└────────┘         └─────────┘
     │
     ├─────► If success: Close circuit
     └─────► If failure: Re-open circuit
```

---

## 🔍 Debugging Routes

### Check which routes are loaded:
```bash
# Gateway actuator endpoint
curl http://localhost:8080/actuator/gateway/routes | jq
```

### Check specific route:
```bash
curl http://localhost:8080/actuator/gateway/routes/user-service-v1 | jq
```

### Test route matching:
```bash
# Should return 200/401/403 (not 404)
curl -v http://localhost:8080/api/v1/users

# 404 means route not configured
# 401 means route works but needs authentication
# 403 means route works but insufficient permissions
# 500 means route works but service has issues
```

### Check Eureka registration:
```bash
# List all registered services
curl http://localhost:8761/eureka/apps

# Check specific service
curl http://localhost:8761/eureka/apps/USER-SERVICE
```

---

## 📝 Summary

✅ **All Routes Configured Correctly**
- Auth Service: Direct pass-through (no prefix stripping)
- User Service: 6 routes with proper ordering
- Media Service: Single catch-all route
- Feed Service: Single catch-all route  
- Messaging Service: REST API + WebSocket routes

✅ **Security Consistent**
- JWT secret shared across all services
- Authentication at gateway level
- Optional re-validation at service level

✅ **Load Balancing Active**
- All routes use `lb://` prefix
- Eureka-based service discovery
- Round-robin distribution

✅ **Performance Optimized**
- Connection pooling enabled
- Circuit breakers configured
- Appropriate timeouts per service

---

**Last Updated:** December 19, 2025  
**Diagram Version:** 1.0  
**Status:** Production Ready ✅

