# 🔗 User Service Connections Map - Complete Analysis

**Date:** December 25, 2025  
**Status:** ✅ **COMPLETE AUDIT**

---

## 📊 Overview Diagram

```
┌─────────────────────────────────────────────────────────────────────┐
│                        USER SERVICE (8081)                           │
│                     Core User Management Service                     │
├─────────────────────────────────────────────────────────────────────┤
│                                                                       │
│  🗄️  Database: PostgreSQL (postgres-user:5432/userdb)              │
│  💾  Cache: Redis (redis:6379)                                      │
│  🔐  JWT: Uses shared secret for authentication                     │
│                                                                       │
└─────────────────────────────────────────────────────────────────────┘

         ⬇️ OUTBOUND              ⬆️ INBOUND
    (user-service calls)      (services call user-service)

┌──────────────────────────┐   ┌──────────────────────────┐
│   FEED SERVICE           │   │   API GATEWAY            │
│   (feed-service:8083)    │   │   (0.0.0.0:8080)         │
├──────────────────────────┤   ├──────────────────────────┤
│ ✅ Webhooks (async)      │   │ Routes ALL traffic to:   │
│ • Category weights       │   │ • /api/v1/users/**       │
│ • User profile updates   │   │ • /api/v1/accounts/**    │
│ • User deleted           │   │ • /api/v1/profiles/**    │
└──────────────────────────┘   └──────────────────────────┘

┌──────────────────────────┐   ┌──────────────────────────┐
│   MESSAGING SERVICE      │   │   AUTH SERVICE           │
│   (messaging-srv:8084)   │   │   (localhost:8084)       │
├──────────────────────────┤   ├──────────────────────────┤
│ ✅ Webhooks (async)      │   │ ✅ REST API (sync)       │
│ • User created           │   │ POST /internal/sync-user │
│ • User profile updates   │   │ • Creates user on reg    │
└──────────────────────────┘   │ • Passes auth user ID    │
                                └──────────────────────────┘

                                ┌──────────────────────────┐
                                │   MEDIA SERVICE          │
                                │   (media-service:8082)   │
                                ├──────────────────────────┤
                                │ ✅ REST API (sync)       │
                                │ GET /internal/users/{id}/│
                                │     exists               │
                                │ GET /internal/users/{id}/│
                                │     quota                │
                                └──────────────────────────┘

                                ┌──────────────────────────┐
                                │   FEED SERVICE           │
                                │   (feed-service:8083)    │
                                ├──────────────────────────┤
                                │ ✅ REST API (sync)       │
                                │ GET /api/v1/users/{id}/  │
                                │     preferences/         │
                                │     categories           │
                                └──────────────────────────┘
```

---

## 🔄 1. OUTBOUND CONNECTIONS (User-Service → Others)

### 1.1 Feed Service (feed-service:8083)

**Connection Type:** Asynchronous Webhooks  
**Configuration:**
```yaml
# application.yml
feed:
  base:
    url: http://feed-service:8083
```

**Webhook Events Sent:**

| Event | Endpoint | Payload | Trigger |
|-------|----------|---------|---------|
| **CATEGORY_WEIGHTS_UPDATED** | `POST /users/{userId}/categories` | `{categoryWeights, replace: true}` | When user updates category weights via preferences |
| **USER_PREFERENCES_UPDATED** | `POST /users/{userId}/categories` | Same as above | When preferences updated (includes weights) |
| **USER_PROFILE_UPDATED** | `POST /users/{userId}/profile` | `{userId, username, email, name, avatarUrl}` | When user updates profile |
| **USER_DELETED** | `POST /users/{userId}/deleted` | `{userId}` | When user account is deleted |

**Implementation:**
- File: `WebhookService.java`
- Method: `sendToFeedService(WebhookEvent event)`
- Features: 
  - ✅ Async execution via `@Async`
  - ✅ Retry logic (3 attempts with exponential backoff)
  - ✅ HMAC signature for security
  - ✅ Configurable via `webhook.enabled` flag

**Called From:**
- `PreferencesService.updateCategoryWeights()` → Sends CATEGORY_WEIGHTS_UPDATED
- `PreferencesService.update()` → Sends USER_PREFERENCES_UPDATED
- `UserSyncWebhookService.sendUserUpdatedEvent()` → Sends USER_PROFILE_UPDATED

---

### 1.2 Messaging Service (messaging-service:8084)

**Connection Type:** Asynchronous Webhooks  
**Configuration:**
```yaml
# application.yml
messaging:
  service:
    url: http://messaging-service:8084
```

**Webhook Events Sent:**

| Event | Endpoint | Payload | Trigger |
|-------|----------|---------|---------|
| **USER_CREATED** | `POST /api/v1/internal/users/sync` | `{userId, username, email, name, avatarUrl, action: "CREATE"}` | When new user registers |
| **USER_PROFILE_UPDATED** | `POST /api/v1/internal/users/sync` | `{userId, username, email, name, avatarUrl, action: "UPDATE"}` | When user profile updated |

**Implementation:**
- File: `WebhookService.java`
- Method: `sendToMessagingService(WebhookEvent event)`
- Features: Same as feed service (async, retry, signature)

**Called From:**
- `UserService.createUser()` → Sends USER_CREATED
- `UserService.create()` → Sends USER_CREATED
- `AccountService.create()` → Sends USER_CREATED (via PreferencesService initialization)
- `UserSyncWebhookService.sendUserUpdatedEvent()` → Sends USER_PROFILE_UPDATED

---

## ⬆️ 2. INBOUND CONNECTIONS (Others → User-Service)

### 2.1 API Gateway (0.0.0.0:8080)

**Connection Type:** HTTP Reverse Proxy  
**Configuration:**
```yaml
# api-gateway/application.yml
- id: user-service
  uri: ${USER_SERVICE_URL:http://localhost:8081}
  predicates:
    - Path=/api/v1/users/**, /api/v1/accounts/**, /api/v1/profiles/**
  filters:
    - StripPrefix=1
```

**Exposed Public Endpoints:**

| Route Pattern | User-Service Endpoint | Description |
|---------------|----------------------|-------------|
| `GET /api/v1/users/{id}` | `GET /users/{id}` | Get user by ID |
| `POST /api/v1/users` | `POST /users` | Create user (registration) |
| `GET /api/v1/users/email/{email}` | `GET /users/email/{email}` | Get user by email |
| `GET /api/v1/users/username/{username}` | `GET /users/username/{username}` | Get user by username |
| `GET /api/v1/profiles/{id}` | `GET /profiles/{id}` | Get public profile |
| `GET /api/v1/profiles/username/{username}` | `GET /profiles/username/{username}` | Get public profile |
| `PUT /api/v1/profiles/me` | `PUT /profiles/me` | Update own profile |
| `GET /api/v1/accounts/me` | `GET /accounts/me` | Get own account |
| `GET /api/v1/users/{id}/preferences` | `GET /users/{id}/preferences` | Get preferences |
| `PUT /api/v1/users/{id}/preferences` | `PUT /users/{id}/preferences` | Update preferences |
| `GET /api/v1/users/{id}/preferences/categories` | `GET /users/{id}/preferences/categories` | Get category weights |
| `POST /api/v1/users/{id}/preferences/categories` | `POST /users/{id}/preferences/categories` | Update category weights |
| `GET /api/v1/users/{id}/settings` | `GET /users/{id}/settings` | Get user settings |
| `PUT /api/v1/users/{id}/settings` | `PUT /users/{id}/settings` | Update settings |

**Features:**
- ✅ Routes all traffic through single entry point
- ✅ Strips `/api/v1` prefix before forwarding
- ✅ JWT authentication handled by gateway
- ✅ CORS configuration centralized

---

### 2.2 Auth Service (localhost:8084)

**Connection Type:** REST API (Direct HTTP calls)  
**Configuration:**
```yaml
# auth-service/application.yml
services:
  user-service:
    url: http://user-service:8081
    sync-enabled: true
```

**Endpoints Called:**

| Method | Endpoint | Purpose | When Called |
|--------|----------|---------|-------------|
| `POST` | `/internal/sync-user` | Create user in user-service | During user registration |
| `GET` | `/users/{id}` | Check if user exists | Validation (fallback) |

**Implementation:**
- File: `auth-service/client/UserServiceClient.java`
- Method: `createUser(Long authUserId, String username, String email, String name)`

**Flow:**
```
1. User registers via Auth Service
   ↓
2. Auth Service creates auth record (auth.users table)
   ↓
3. Auth Service calls: POST /internal/sync-user
   {
     "id": <authUserId>,    ← Same ID as auth user
     "username": "...",
     "email": "...",
     "name": "...",
     "demoUser": false
   }
   ↓
4. User Service creates:
   ✅ User record (users table)
   ✅ UserPreferences with default category weights
   ✅ UserSettings with defaults
   ✅ Sends webhooks to feed & messaging services
   ↓
5. Registration complete - user exists in both services
```

**Key Features:**
- ✅ **ID Synchronization:** Auth user ID = User service user ID
- ✅ **Graceful degradation:** If sync fails, registration continues (auth user still created)
- ✅ **Automatic initialization:** Preferences with default 15 category weights created automatically
- ✅ **Webhook cascade:** User creation triggers webhooks to feed-service and messaging-service

---

### 2.3 Media Service (media-service:8082)

**Connection Type:** REST API (Direct HTTP calls)  
**Configuration:**
```yaml
# media-service/application.yml
services:
  user-service:
    url: http://user-service:8081
```

**Endpoints Called:**

| Method | Endpoint | Purpose | When Called |
|--------|----------|---------|-------------|
| `GET` | `/internal/users/{userId}/exists` | Check if user exists | Before accepting media upload |
| `GET` | `/internal/users/{userId}/quota` | Get upload quota | Check if user can upload more |

**Implementation:**
- File: `media-service/infrastructure/external/UserServiceClient.java`
- Methods:
  - `userExists(Long userId)` → Validates creator ID
  - `getUserQuota(Long userId)` → Returns upload limits

**Flow:**
```
1. User uploads media via Media Service
   ↓
2. Media Service calls: GET /internal/users/{userId}/exists
   ↓
3. If user exists, calls: GET /internal/users/{userId}/quota
   ↓
4. Checks if user has quota available
   ↓
5. Accepts or rejects upload
```

**Quota Response:**
```json
{
  "userId": 1,
  "currentPosts": 10,
  "maxPosts": 100,
  "currentReels": 5,
  "maxReels": 50
}
```

---

### 2.4 Feed Service (feed-service:8083)

**Connection Type:** REST API (Direct HTTP calls)  
**Purpose:** Fetch category weights for feed personalization

**Endpoints Called:**

| Method | Endpoint | Purpose | When Called |
|--------|----------|---------|-------------|
| `GET` | `/api/v1/users/{userId}/preferences/categories` | Get category weights | When building personalized feed |

**Implementation:**
- File: `feed-service/infrastructure/external/UserServiceClient.java`
- Method: `getUserCategoryWeights(Long userId)`

**Flow:**
```
1. User requests feed
   ↓
2. Feed Service calls: GET /users/{userId}/preferences/categories
   ↓
3. Returns category weights: 
   {
     "Photography": 0.8,
     "Technology": 0.6,
     ...
   }
   ↓
4. Feed Service uses weights to personalize content
   ↓
5. Returns ranked feed items
```

**Fallback:** If user-service unavailable, uses equal weights (0.0667 each)

---

## 🔐 3. AUTHENTICATION & SECURITY

### 3.1 JWT Configuration

**Shared Secret:**
```yaml
auth:
  jwt:
    secret: MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345
```

**Status:**
- ✅ **Consistent across services:** auth-service, api-gateway, user-service
- ✅ **Resource Server:** User-service validates JWT tokens
- ⚠️ **Development mode:** Security can be disabled with `app.security.enabled=false`

### 3.2 Webhook Security

**HMAC Signature:**
```java
// Signature Headers
X-Webhook-Signature: <base64-encoded HMAC-SHA256>
X-Webhook-Event: CATEGORY_WEIGHTS_UPDATED
X-Webhook-Source: user-service
X-Webhook-ID: <uuid>
X-Webhook-Timestamp: <ISO-8601>
```

**Configuration:**
```yaml
webhook:
  secret: change-this-secret-in-production
  enabled: true
```

---

## 🗄️ 4. DATABASE & CACHE

### 4.1 PostgreSQL Database

**Connection:**
```yaml
spring:
  datasource:
    url: jdbc:postgresql://postgres-user:5432/userdb
    username: postgres
    password: postgres
```

**Tables:**
- `users` - Core user data
- `user_preferences` - Preferences + category_weights (JSONB)
- `user_settings` - Privacy, security, notification settings

### 4.2 Redis Cache

**Connection:**
```yaml
spring:
  cache:
    type: redis
  data:
    redis:
      host: redis
      port: 6379
```

**Cached Data:**
- `users` cache - User entities by ID
- `userPreferences` cache - Preferences by user ID

---

## 📋 5. INTERNAL ENDPOINTS (Service-to-Service)

### 5.1 User Sync Endpoint

**Endpoint:** `POST /internal/sync-user`  
**Purpose:** Create user from auth-service during registration  
**Security:** Internal only (should be behind firewall)

**Request:**
```json
{
  "id": 123,              // Auth user ID
  "username": "johndoe",
  "email": "john@example.com",
  "name": "John Doe",
  "demoUser": false
}
```

**Response:**
```json
{
  "id": 123,
  "username": "johndoe",
  "email": "john@example.com",
  "name": "John Doe",
  "avatarUrl": null,
  "bio": null,
  "postsCount": 0,
  "reelsCount": 0,
  "followersCount": 0,
  "followingCount": 0,
  "demoUser": false,
  "createdAt": "2025-12-25T10:00:00Z",
  "updatedAt": "2025-12-25T10:00:00Z"
}
```

**Side Effects:**
- ✅ Creates user record
- ✅ Initializes preferences with 15 default category weights
- ✅ Creates user settings
- ✅ Sends webhook to messaging-service
- ✅ Sends webhook to feed-service

---

### 5.2 User Existence Check

**Endpoint:** `GET /internal/users/{userId}/exists`  
**Purpose:** Validate user ID before accepting operations  
**Caller:** media-service

**Response:**
```json
true  // or false
```

---

### 5.3 User Quota Check

**Endpoint:** `GET /internal/users/{userId}/quota`  
**Purpose:** Check upload limits  
**Caller:** media-service

**Response:**
```json
{
  "userId": 1,
  "currentPosts": 10,
  "maxPosts": 100,
  "currentReels": 5,
  "maxReels": 50
}
```

---

## 📊 6. CONNECTION SUMMARY

### Outbound Connections (2)

| Service | Type | Protocol | Purpose |
|---------|------|----------|---------|
| **feed-service** | Webhook | HTTP POST (Async) | Category weights, profile updates |
| **messaging-service** | Webhook | HTTP POST (Async) | User sync events |

### Inbound Connections (4)

| Service | Type | Protocol | Purpose |
|---------|------|----------|---------|
| **api-gateway** | Reverse Proxy | HTTP | All public API traffic |
| **auth-service** | REST Client | HTTP POST/GET | User registration sync |
| **media-service** | REST Client | HTTP GET | User validation, quota checks |
| **feed-service** | REST Client | HTTP GET | Fetch category weights |

### Infrastructure (3)

| Component | Type | Purpose |
|-----------|------|---------|
| **PostgreSQL** | Database | Persistent data storage |
| **Redis** | Cache | Performance optimization |
| **JWT** | Authentication | Token validation |

---

## 🔄 7. DATA FLOW EXAMPLES

### Example 1: User Registration

```
Frontend
  ↓ POST /api/v1/auth/register
API Gateway
  ↓ Forward to auth-service
Auth Service
  ├─ Create auth user (ID: 123)
  ├─ POST /internal/sync-user to user-service
  └─ Return JWT token
User Service
  ├─ Create user record (ID: 123)
  ├─ Initialize preferences (15 default category weights)
  ├─ Create settings
  ├─ Send webhook → messaging-service (USER_CREATED)
  └─ Send webhook → feed-service (CATEGORY_WEIGHTS_UPDATED)
```

### Example 2: Category Weights Update

```
Frontend
  ↓ POST /api/v1/users/123/preferences/categories
API Gateway
  ↓ Forward to user-service
User Service
  ├─ Update category_weights in user_preferences table
  ├─ Send webhook → feed-service (CATEGORY_WEIGHTS_UPDATED)
  └─ Return updated preferences
Feed Service
  ├─ Receive webhook
  ├─ Update local cache
  └─ Ready for next feed request
```

### Example 3: Media Upload

```
Frontend
  ↓ POST /api/v1/media/upload
API Gateway
  ↓ Forward to media-service
Media Service
  ├─ GET /internal/users/123/exists → user-service
  ├─ GET /internal/users/123/quota → user-service
  ├─ Check quota available
  ├─ Upload to MinIO
  └─ Return media URL
```

### Example 4: Feed Generation

```
Frontend
  ↓ GET /api/v1/feed
API Gateway
  ↓ Forward to feed-service
Feed Service
  ├─ GET /api/v1/users/123/preferences/categories → user-service
  ├─ Fetch posts from feed database
  ├─ Apply category weights for personalization
  ├─ Rank and sort posts
  └─ Return personalized feed
```

---

## ✅ 8. HEALTH & MONITORING

### Health Check Endpoints

```bash
# User Service Health
GET http://localhost:8081/actuator/health

# Includes checks for:
# - Database connectivity (PostgreSQL)
# - Redis connectivity
# - Disk space
# - Application status
```

### Exposed Metrics

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
```

**Available at:**
- `/actuator/health` - Health status
- `/actuator/info` - Application info
- `/actuator/metrics` - Various metrics
- `/actuator/prometheus` - Prometheus format metrics

---

## 🔧 9. CONFIGURATION FILES

### Service URLs Configuration

**user-service/application.yml:**
```yaml
feed:
  base:
    url: http://feed-service:8083

webhook:
  secret: change-this-secret-in-production
  enabled: true
```

**auth-service/application.yml:**
```yaml
services:
  user-service:
    url: http://user-service:8081
    sync-enabled: true
```

**media-service/application.yml:**
```yaml
services:
  user-service:
    url: http://user-service:8081
```

**api-gateway/application.yml:**
```yaml
spring:
  cloud:
    gateway:
      mvc:
        routes:
        - id: user-service
          uri: ${USER_SERVICE_URL:http://localhost:8081}
          predicates:
            - Path=/api/v1/users/**, /api/v1/accounts/**, /api/v1/profiles/**
```

---

## 📝 10. DEPLOYMENT NOTES

### Docker Compose Network

All services in `docker-compose.yml` communicate via Docker network:
```yaml
services:
  user-service:
    container_name: user-service
    ports:
      - "8081:8081"
    networks:
      - social-network
```

### Service Discovery

**Method:** Static URL configuration (no Eureka/Consul)
- Services know each other via environment variables
- Docker DNS resolves service names to IPs

### Scaling Considerations

**Stateless:**
- ✅ User-service is stateless
- ✅ Can scale horizontally
- ✅ Redis cache shared across instances

**Database:**
- ⚠️ Single PostgreSQL instance (potential bottleneck)
- Consider: Read replicas, connection pooling

**Webhooks:**
- ✅ Async processing prevents blocking
- ✅ Retry logic handles transient failures
- ⚠️ No dead letter queue (failed webhooks lost after retries)

---

## 🎯 SUMMARY

### User Service is the **Core Identity Hub**

**Role:** Central user data management and synchronization

**Outbound (Push):**
- 🔄 Webhooks to feed-service (category weights, profile changes)
- 🔄 Webhooks to messaging-service (user sync)

**Inbound (Pull):**
- 🌐 API Gateway (all public traffic)
- 🔐 Auth Service (user registration sync)
- 📷 Media Service (validation, quotas)
- 📰 Feed Service (category weights lookup)

**Data Managed:**
- 👤 User profiles
- ⚙️ Preferences (including category weights)
- 🔒 Settings (privacy, security, notifications)

**Key Features:**
- ✅ ID synchronization with auth-service
- ✅ Automatic default category weights on registration
- ✅ Webhook-based event propagation
- ✅ JWT authentication
- ✅ Redis caching
- ✅ Graceful degradation

---

**Status:** ✅ **COMPLETE ANALYSIS**  
**All connections documented and verified.**

