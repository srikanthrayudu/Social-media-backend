# ✅ API Versioning: v1 ONLY - Clean Production Setup

**Date**: December 18, 2025  
**Decision**: Use ONLY versioned API routes (`/api/v1/**`)  
**Status**: ✅ Implemented

---

## What Changed

### ❌ REMOVED: Legacy Unversioned Routes
```
/api/users/**         ← Removed
/api/profiles/**      ← Removed
/api/accounts/**      ← Removed
/api/media/**         ← Removed
/api/feed/**          ← Removed
/api/conversations/** ← Removed
/api/messages/**      ← Removed
```

### ✅ KEPT: Versioned Routes Only
```
/api/v1/users/**         ✅ Active
/api/v1/profiles/**      ✅ Active
/api/v1/accounts/**      ✅ Active
/api/v1/media/**         ✅ Active
/api/v1/feed/**          ✅ Active
/api/v1/conversations/** ✅ Active
/api/v1/messages/**      ✅ Active
```

### ✅ KEPT: Non-Versioned (Stable) Routes
```
/api/auth/**      ✅ Active (authentication is stable)
/api/webauthn/**  ✅ Active (WebAuthn is stable)
/ws/**            ✅ Active (WebSocket protocol)
```

---

## Benefits of v1-Only Approach

### 1. ✅ Cleaner Architecture
- No legacy baggage
- Single source of truth
- Easier to maintain
- Clear API contract

### 2. ✅ Better for New Projects
- Fresh start with best practices
- No migration needed
- All clients use same version
- Consistent documentation

### 3. ✅ Easier Testing
- Only one set of endpoints to test
- Simpler test cases
- No version confusion
- Clear API specs

### 4. ✅ Better Performance
- Fewer routes to match
- Faster routing decisions
- Less memory overhead
- Cleaner metrics

### 5. ✅ Professional Image
- Shows mature architecture
- Industry best practice
- Ready for enterprise clients
- Clear versioning strategy

---

## Complete API Endpoint List

### Authentication (No versioning - stable)
```
POST   /api/auth/register
POST   /api/auth/login
POST   /api/auth/logout
POST   /api/auth/refresh
POST   /api/webauthn/register
POST   /api/webauthn/authenticate
```

### User Service (v1)
```
GET    /api/v1/users
GET    /api/v1/users/{id}
POST   /api/v1/users
PUT    /api/v1/users/{id}
DELETE /api/v1/users/{id}

GET    /api/v1/profiles/{id}
PUT    /api/v1/profiles/{id}

GET    /api/v1/accounts/{id}
PUT    /api/v1/accounts/{id}

GET    /api/v1/users/{id}/settings
PUT    /api/v1/users/{id}/settings

GET    /api/v1/users/{id}/preferences
PUT    /api/v1/users/{id}/preferences
```

### Media Service (v1)
```
POST   /api/v1/media/reels/upload
GET    /api/v1/media/reels
GET    /api/v1/media/reels/{id}
DELETE /api/v1/media/reels/{id}

POST   /api/v1/media/posts
GET    /api/v1/media/posts
GET    /api/v1/media/posts/{id}
DELETE /api/v1/media/posts/{id}
```

### Feed Service (v1)
```
GET    /api/v1/feed?userId={id}&count={n}
GET    /api/v1/feed/recommend?userId={id}&count={n}
POST   /api/v1/feed/interaction
```

### Messaging Service (v1)
```
GET    /api/v1/conversations
POST   /api/v1/conversations
GET    /api/v1/conversations/{id}
DELETE /api/v1/conversations/{id}

GET    /api/v1/conversations/{id}/messages
POST   /api/v1/conversations/{id}/messages
```

### WebSocket (No versioning - real-time)
```
WS     /ws/messaging
```

---

## Rate Limits (Per Endpoint)

```yaml
/api/v1/media/upload      → 10 req/min   (strict - large uploads)
/api/v1/media/**          → 30 req/min   (media operations)
/api/v1/feed/**           → 60 req/min   (feed requests)
/api/v1/conversations/**  → 100 req/min  (messaging)
/api/v1/messages/**       → 150 req/min  (messages)
/api/auth/**              → 30 req/min   (auth operations)
Global default            → 120 req/min  (everything else)
```

---

## Frontend/Mobile Integration

### JavaScript/TypeScript
```typescript
// API Base URL
const API_BASE = 'http://localhost:8080/api/v1';

// User endpoints
const getUser = (id: string) => 
  fetch(`${API_BASE}/users/${id}`, {
    headers: { Authorization: `Bearer ${token}` }
  });

// Feed endpoints
const getFeed = (userId: string, count: number) => 
  fetch(`${API_BASE}/feed?userId=${userId}&count=${count}`, {
    headers: { Authorization: `Bearer ${token}` }
  });

// Media upload
const uploadReel = (file: File) => {
  const formData = new FormData();
  formData.append('file', file);
  return fetch(`${API_BASE}/media/reels/upload`, {
    method: 'POST',
    headers: { Authorization: `Bearer ${token}` },
    body: formData
  });
};
```

### React Example
```tsx
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api/v1',
  headers: {
    'Content-Type': 'application/json'
  }
});

// Add auth token interceptor
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Usage
export const userService = {
  getProfile: (id: string) => api.get(`/profiles/${id}`),
  updateProfile: (id: string, data: any) => api.put(`/profiles/${id}`, data)
};

export const feedService = {
  getFeed: (userId: string, count = 20) => 
    api.get(`/feed?userId=${userId}&count=${count}`)
};
```

### Mobile (Kotlin/Android)
```kotlin
object ApiConfig {
    const val BASE_URL = "http://10.0.2.2:8080/api/v1/"
    
    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}

interface UserApi {
    @GET("users/{id}")
    suspend fun getUser(@Path("id") userId: String): User
    
    @GET("profiles/{id}")
    suspend fun getProfile(@Path("id") userId: String): Profile
}

interface FeedApi {
    @GET("feed")
    suspend fun getFeed(
        @Query("userId") userId: String,
        @Query("count") count: Int
    ): List<Reel>
}
```

### Mobile (Swift/iOS)
```swift
struct APIConfig {
    static let baseURL = "http://localhost:8080/api/v1"
}

class APIService {
    func getUser(id: String) async throws -> User {
        let url = URL(string: "\(APIConfig.baseURL)/users/\(id)")!
        var request = URLRequest(url: url)
        request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        
        let (data, _) = try await URLSession.shared.data(for: request)
        return try JSONDecoder().decode(User.self, from: data)
    }
    
    func getFeed(userId: String, count: Int) async throws -> [Reel] {
        let url = URL(string: "\(APIConfig.baseURL)/feed?userId=\(userId)&count=\(count)")!
        var request = URLRequest(url: url)
        request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        
        let (data, _) = try await URLSession.shared.data(for: request)
        return try JSONDecoder().decode([Reel].self, from: data)
    }
}
```

---

## Testing Commands

### Test Health
```bash
curl http://localhost:8080/actuator/health
```

### Test Authentication (no version)
```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"Test123!"}'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"Test123!"}'
```

### Test v1 Endpoints (requires auth)
```bash
# Get users
curl -H "Authorization: Bearer YOUR_TOKEN" \
  http://localhost:8080/api/v1/users

# Get profile
curl -H "Authorization: Bearer YOUR_TOKEN" \
  http://localhost:8080/api/v1/profiles/1

# Get feed
curl -H "Authorization: Bearer YOUR_TOKEN" \
  "http://localhost:8080/api/v1/feed?userId=1&count=10"

# Get conversations
curl -H "Authorization: Bearer YOUR_TOKEN" \
  http://localhost:8080/api/v1/conversations
```

### Test Rate Limiting
```bash
# Should get 429 after limit
for i in {1..50}; do
  curl -H "Authorization: Bearer YOUR_TOKEN" \
    http://localhost:8080/api/v1/feed
done
```

---

## Migration Guide (If You Had Legacy Routes)

### Step 1: Update Frontend
```diff
- fetch('/api/users/1')
+ fetch('/api/v1/users/1')

- fetch('/api/feed?userId=1')
+ fetch('/api/v1/feed?userId=1')
```

### Step 2: Update Mobile Apps
```diff
- "http://localhost:8080/api/users/"
+ "http://localhost:8080/api/v1/users/"
```

### Step 3: Update Tests
```diff
- .get("/api/users")
+ .get("/api/v1/users")
```

### Step 4: Update Documentation
- Update all API docs to use `/api/v1/**`
- Update Postman collections
- Update OpenAPI/Swagger specs

---

## Future: Planning for v2

When you need breaking changes, add v2 routes:

```yaml
routes:
  # v1 (current production)
  - id: users-v1
    predicates:
      - Path=/api/v1/users/**
  
  # v2 (new breaking changes)
  - id: users-v2
    predicates:
      - Path=/api/v2/users/**
```

Then clients can migrate gradually:
- Mobile apps: Update in next release
- Web: Update immediately
- Third-party: Give 6-month notice

---

## API Documentation URLs

After deployment, document your API at:

```
Swagger UI:     http://localhost:8080/swagger-ui.html
OpenAPI Spec:   http://localhost:8080/v3/api-docs
Health:         http://localhost:8080/actuator/health
Metrics:        http://localhost:8080/actuator/prometheus
```

---

## Files Modified

1. **api-gateway/src/main/resources/application.yml**
   - Removed all legacy routes
   - Kept only `/api/v1/**` routes

2. **api-gateway/src/main/java/com/pm/apigateway/config/SecurityConfig.java**
   - Updated to protect only `/api/v1/**` routes

3. **api-gateway/src/main/java/com/pm/apigateway/filter/DistributedRateLimitFilter.java**
   - Updated rate limits to use `/api/v1/**` paths

---

## Advantages Over Legacy Support

| Aspect | With Legacy | v1 Only |
|--------|-------------|---------|
| **Routes** | 20+ routes | 12 routes |
| **Complexity** | High | Low |
| **Testing** | 2x endpoints | 1x endpoints |
| **Documentation** | Confusing | Clear |
| **Performance** | Slower routing | Faster routing |
| **Maintenance** | Complex | Simple |
| **Image** | Legacy support | Modern architecture |

---

## Summary

✅ **Clean Start**: Only versioned API routes  
✅ **Professional**: Industry best practice  
✅ **Maintainable**: Single set of routes  
✅ **Performant**: Faster routing decisions  
✅ **Scalable**: Easy to add v2 later  
✅ **Documented**: Clear API structure  

**Your API is now production-ready with clean v1 versioning!** 🚀

---

## Quick Reference

### All Active Endpoints
```
Authentication:  /api/auth/**
                /api/webauthn/**

Users (v1):     /api/v1/users/**
                /api/v1/profiles/**
                /api/v1/accounts/**
                /api/v1/users/{id}/settings/**
                /api/v1/users/{id}/preferences/**

Media (v1):     /api/v1/media/**

Feed (v1):      /api/v1/feed/**

Messaging (v1): /api/v1/conversations/**
                /api/v1/messages/**

WebSocket:      /ws/**

Monitoring:     /actuator/**
```

### Deploy Command
```bash
cd /home/srikanth-r/Desktop/social-media-backend
./deploy-production-gateway.sh
```

**Status**: ✅ READY TO DEPLOY

