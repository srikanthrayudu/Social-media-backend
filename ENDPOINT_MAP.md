# Social Media Backend - Complete Endpoint Map

## 🎯 API Gateway: http://localhost:8080

```
📍 ALL REQUESTS GO THROUGH API GATEWAY
└─ /api/v1/*
   │
   ├─ 🔐 AUTH SERVICE (/auth/**)
   │  ├─ POST   /api/v1/auth/register
   │  ├─ POST   /api/v1/auth/login
   │  ├─ GET    /api/v1/auth/me
   │  ├─ POST   /api/v1/auth/forgot-password
   │  ├─ POST   /api/v1/auth/reset-password
   │  ├─ GET    /api/v1/auth/verify-email?token=...
   │  └─ POST   /api/v1/auth/resend-verification
   │
   ├─ 👤 USER SERVICE - 3 Controllers
   │  │
   │  ├─ 📋 ACCOUNTS (/accounts/**) - Core account data
   │  │  ├─ POST   /api/v1/accounts
   │  │  ├─ GET    /api/v1/accounts/{userId}
   │  │  ├─ GET    /api/v1/accounts/email/{email}
   │  │  └─ PUT    /api/v1/accounts/{userId}
   │  │
   │  ├─ 🔧 USERS (/users/**) - Admin/Internal operations
   │  │  ├─ GET    /api/v1/users
   │  │  ├─ GET    /api/v1/users/{id}
   │  │  ├─ GET    /api/v1/users/email/{email}
   │  │  ├─ GET    /api/v1/users/username/{username}
   │  │  ├─ POST   /api/v1/users
   │  │  ├─ PUT    /api/v1/users/{id}
   │  │  ├─ DELETE /api/v1/users/{id}
   │  │  ├─ GET    /api/v1/users/{userId}/settings
   │  │  ├─ PUT    /api/v1/users/{userId}/settings
   │  │  ├─ GET    /api/v1/users/{userId}/preferences
   │  │  └─ PUT    /api/v1/users/{userId}/preferences
   │  │
   │  └─ 🌐 PROFILES (/profiles/**) - Public-facing with privacy
   │     ├─ GET    /api/v1/profiles/{userId}
   │     ├─ GET    /api/v1/profiles/username/{username}
   │     ├─ GET    /api/v1/profiles/me [AUTH]
   │     └─ PUT    /api/v1/profiles/me [AUTH]
   │
   ├─ 📸 MEDIA SERVICE
   │  │
   │  ├─ 📄 POSTS (/media/posts/**)
   │  │  ├─ POST   /api/v1/media/posts/text [AUTH]
   │  │  ├─ POST   /api/v1/media/posts [AUTH] (multipart)
   │  │  ├─ GET    /api/v1/media/posts/{postId}
   │  │  ├─ GET    /api/v1/media/posts/creator/{creatorId}
   │  │  ├─ PUT    /api/v1/media/posts/{postId} [AUTH]
   │  │  └─ DELETE /api/v1/media/posts/{postId} [AUTH]
   │  │
   │  └─ 🎬 REELS (/media/reels/**)
   │     ├─ POST   /api/v1/media/reels [AUTH] (multipart)
   │     ├─ POST   /api/v1/media/reels/chunked/init [AUTH]
   │     ├─ POST   /api/v1/media/reels/chunked/upload/{sessionId} [AUTH]
   │     ├─ POST   /api/v1/media/reels/chunked/complete/{sessionId} [AUTH]
   │     ├─ GET    /api/v1/media/reels/{reelId}
   │     ├─ GET    /api/v1/media/reels/creator/{creatorId}
   │     ├─ GET    /api/v1/media/reels/search?query=...
   │     ├─ POST   /api/v1/media/reels/{reelId}/interactions [AUTH]
   │     ├─ PUT    /api/v1/media/reels/{reelId} [AUTH]
   │     └─ DELETE /api/v1/media/reels/{reelId} [AUTH]
   │
   ├─ 🎯 FEED SERVICE (/feed/**)
   │  ├─ GET    /api/v1/feed?userId={id}&count=100
   │  ├─ GET    /api/v1/feed/recommend?userId={id}&count=100
   │  └─ POST   /api/v1/feed/interaction
   │
   ├─ 💬 COMMENT SERVICE (/comments/**)
   │  ├─ POST   /api/v1/comments [AUTH]
   │  ├─ POST   /api/v1/comments/replies [AUTH]
   │  ├─ GET    /api/v1/comments/{commentId}
   │  ├─ GET    /api/v1/comments/post/{postId}
   │  ├─ GET    /api/v1/comments/{commentId}/replies
   │  ├─ PUT    /api/v1/comments/{commentId} [AUTH]
   │  ├─ DELETE /api/v1/comments/{commentId} [AUTH]
   │  ├─ POST   /api/v1/comments/{commentId}/like [AUTH]
   │  └─ DELETE /api/v1/comments/{commentId}/like [AUTH]
   │
   ├─ 📩 MESSAGING SERVICE
   │  │
   │  ├─ 💼 CONVERSATIONS (/conversations/**)
   │  │  ├─ POST   /api/v1/conversations [AUTH]
   │  │  ├─ GET    /api/v1/conversations [AUTH]
   │  │  ├─ GET    /api/v1/conversations/{conversationId} [AUTH]
   │  │  ├─ POST   /api/v1/conversations/{id}/participants/{userId} [AUTH]
   │  │  ├─ DELETE /api/v1/conversations/{id}/participants/{userId} [AUTH]
   │  │  └─ POST   /api/v1/conversations/{id}/leave [AUTH]
   │  │
   │  └─ ✉️ MESSAGES (/messages/**)
   │     ├─ POST   /api/v1/messages [AUTH]
   │     ├─ GET    /api/v1/messages?conversationId={id} [AUTH]
   │     ├─ GET    /api/v1/messages/{messageId} [AUTH]
   │     ├─ PUT    /api/v1/messages/{messageId} [AUTH]
   │     ├─ DELETE /api/v1/messages/{messageId} [AUTH]
   │     └─ POST   /api/v1/messages/{messageId}/read [AUTH]
   │
   └─ 🔗 SOCIAL GRAPH SERVICE (/social-graph/**)
      ├─ POST   /api/v1/social-graph/follow [AUTH]
      ├─ POST   /api/v1/social-graph/unfollow [AUTH]
      ├─ POST   /api/v1/social-graph/block [AUTH]
      ├─ GET    /api/v1/social-graph/users/{id}/connections?type={FOLLOWERS|FOLLOWING|BLOCKED}
      ├─ GET    /api/v1/social-graph/users/{id1}/mutual/{id2}
      ├─ GET    /api/v1/social-graph/users/{id}/followers/count
      └─ GET    /api/v1/social-graph/users/{id}/following/count
```

## 🔌 WebSocket Connection (Direct to Messaging Service)

```
⚡ WEBSOCKET - BYPASSES GATEWAY
└─ ws://localhost:8087/ws
   ├─ AUTH message (send JWT token on connect)
   ├─ MESSAGE (send message)
   ├─ TYPING (typing indicator)
   ├─ READ (mark as read)
   └─ PING (keep-alive)
```

## 🎨 User Service - Three Controllers Explained

The User Service has **3 different endpoint groups** for different purposes:

### 1️⃣ `/api/v1/accounts/**` - AccountController
**Purpose:** Core account management (email, password, verification)
- Used by auth service for account creation
- Manages credentials and verification status
- Low-level account operations

**Example:** Create account, verify email, update password

### 2️⃣ `/api/v1/users/**` - UserController  
**Purpose:** Admin/internal user management
- Full user data access (admin operations)
- Internal service-to-service calls
- User CRUD operations

**Example:** List all users, delete user, get user by email (for login)

### 3️⃣ `/api/v1/profiles/**` - ProfileController
**Purpose:** Public-facing profile with privacy controls
- Public profiles (limited data - no email, phone, birthdate)
- Private profile for authenticated user (`/me`)
- User profile updates

**Example:** View someone's profile, update your own profile

## 📊 Data Flow Example

### Creating a Post and Commenting

```
1. User Login
   POST /api/v1/auth/login
   ├─ Gateway → Auth Service
   └─ Returns: { token, userId }

2. Create Post
   POST /api/v1/media/posts/text
   ├─ Client sends: Authorization header with JWT
   ├─ Gateway validates JWT
   ├─ Gateway adds X-User-Id header
   ├─ Gateway → Media Service
   └─ Returns: { postId, title, content, ... }

3. Get Feed
   GET /api/v1/feed?userId=123&count=50
   ├─ Gateway → Feed Service
   ├─ Feed Service queries content from database
   └─ Returns: [ { reelId, title, ... }, ... ]

4. Comment on Post
   POST /api/v1/comments
   ├─ Client sends: { postId, content, ... }
   ├─ Gateway validates JWT
   ├─ Gateway → Comment Service
   └─ Returns: { commentId, content, createdAt, ... }

5. Get Comments
   GET /api/v1/comments/post/{postId}
   ├─ Gateway → Comment Service
   └─ Returns: [ { commentId, content, ... }, ... ]
```

## 🔄 Gateway Routing Logic

### How StripPrefix Works

**Client Request:**
```
GET /api/v1/users/123
```

**Gateway Processing:**
1. Matches route: `Path=/api/v1/users/**`
2. Applies `StripPrefix=1` (removes `/api`)
3. Forwards to user-service: `GET /v1/users/123`

**Service receives:**
```
GET /v1/users/123
Host: localhost:8081
X-User-Id: 123 (if authenticated)
```

### Authentication Flow

```
Client Request
    ↓
┌──────────────────────┐
│   API Gateway :8080  │
│                      │
│  1. Check JWT token  │
│  2. Validate token   │
│  3. Extract user ID  │
│  4. Add X-User-Id    │
└──────────┬───────────┘
           ↓
    ┌──────────────┐
    │   Service    │
    │ (gets userId │
    │  from header)│
    └──────────────┘
```

## 🏗️ Architecture Summary

```
┌─────────────────────────────────────────────────────────┐
│                    API Gateway :8080                     │
│  • JWT Validation                                       │
│  • Routing                                              │
│  • CORS                                                 │
│  • Rate Limiting                                        │
└───────────────────────┬─────────────────────────────────┘
                        │
        ┌───────────────┼───────────────┬─────────────┐
        ↓               ↓               ↓             ↓
    ┌────────┐    ┌──────────┐    ┌────────┐   ┌──────────┐
    │  Auth  │    │   User   │    │ Media  │   │   Feed   │
    │  :8084 │    │  :8081   │    │ :8082  │   │  :8083   │
    └────────┘    └──────────┘    └────────┘   └──────────┘
         │              │               │             │
    ┌────────┐    ┌──────────┐    ┌──────────┐ ┌─────────┐
    │Postgres│    │Postgres  │    │Postgres  │ │ MongoDB │
    │ authdb │    │ userdb   │    │ mediadb  │ │         │
    └────────┘    └──────────┘    └──────────┘ └─────────┘

        ┌─────────────────┬─────────────────┬──────────────┐
        ↓                 ↓                 ↓              ↓
    ┌─────────┐    ┌───────────┐    ┌──────────┐  ┌──────────┐
    │ Comment │    │ Messaging │    │  Social  │  │  Redis   │
    │  :8085  │    │   :8087   │    │  Graph   │  │  :6379   │
    └─────────┘    └───────────┘    │  :8086   │  └──────────┘
         │              │            └──────────┘
    ┌─────────┐    ┌─────────┐          │
    │ MongoDB │    │ MongoDB │     ┌─────────┐
    │         │    │         │     │ MongoDB │
    └─────────┘    └─────────┘     └─────────┘
```

## 📝 Key Concepts for AI Agent

1. **Always use API Gateway** (port 8080) - Never hit services directly
2. **Include `/api` prefix** - All client requests start with `/api/v1/...`
3. **JWT in Authorization header** - `Authorization: Bearer {token}`
4. **User Service has 3 controllers** - accounts, users, profiles (different purposes)
5. **StripPrefix removes `/api`** - Gateway strips it before forwarding
6. **X-User-Id auto-added** - Gateway extracts from JWT and adds to requests
7. **WebSocket connects directly** - Messaging WS bypasses gateway (ws://localhost:8087/ws)
8. **Demo credentials available** - demotest / Demo@test1

## 🚀 Getting Started Checklist

- [ ] Ensure all services are running (`./check-services-health.sh`)
- [ ] Login with demo credentials to get JWT token
- [ ] Store token for authenticated requests
- [ ] Use API Gateway base URL: `http://localhost:8080`
- [ ] Include `/api/v1/` prefix in all requests
- [ ] Add `Authorization: Bearer {token}` header for protected endpoints
- [ ] Handle 401 errors by re-authenticating
- [ ] Use pagination for list endpoints
- [ ] Follow REST conventions (GET, POST, PUT, DELETE)

---

**For complete details, see:**
- `AI_AGENT_API_DOCUMENTATION.md` - Full API documentation
- `AI_AGENT_QUICK_REFERENCE.md` - Quick reference guide

